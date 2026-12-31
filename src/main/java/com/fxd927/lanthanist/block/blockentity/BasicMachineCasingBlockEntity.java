package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.capabilities.AdjacentCapability;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.item.SidedItemHandler;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightRequirement;
import com.fxd927.lanthanist.light.LightSplit;
import com.fxd927.lanthanist.light.LightStorage;
import com.fxd927.lanthanist.light.LightTransfer;
import com.fxd927.lanthanist.light.SidedLightStorage;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.machine.CasingMachine;
import com.fxd927.lanthanist.panel.PanelType;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class BasicMachineCasingBlockEntity extends BlockEntity implements ILightStorageProvider {
    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;
    private static final int SLOT_COUNT = 2;

    private static final int CAPACITY = 10_000;
    private static final int MAX_RECEIVE = 1000;
    private static final int MAX_EXTRACT = 100;
    private static final int EJECT_INTERVAL = 8;
    private static final int SPLIT_PER_PANEL = 25;
    private static final int ACTIVE_DURATION = 20;


    private final Map<Direction, ItemStack> panels = new EnumMap<>(Direction.class);
    private final LightStorage storage = new LightStorage(CAPACITY, MAX_RECEIVE, MAX_EXTRACT, this::isUsable) {
        @Override
        protected int getDisposableAmount() {
            return currentLight == null ? 0 : getLeftoverOf(currentLight, countPropertyPanels());
        }

        @Override
        protected void onChanged() {
            setChanged();
        }
    };
    private final List<LightStorage> splitLights = Stream.generate(this::createSplitLight).limit(LightSplit.PARTS).toList();
    private final ILightStorage lightInput = SidedLightStorage.input(storage);
    private final ILightStorage lightOutput = SidedLightStorage.output(storage);
    private final List<SidedLightStorage> splitOutputs = splitLights.stream().map(SidedLightStorage::output).toList();
    private final AdjacentCapability<ILightStorage> adjacentLight = new AdjacentCapability<>(LanthanistCapabilities.LightStorage.BLOCK);
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && (machine == null || findProcess(stack) != null);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            boolean waiting = slot == INPUT_SLOT && findProcess(getStackInSlot(slot)) != null;
            return waiting ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler itemInput = SidedItemHandler.input(inventory);
    private final IItemHandler itemOutput = SidedItemHandler.output(inventory);
    private final AdjacentCapability<IItemHandler> adjacentItems = new AdjacentCapability<>(Capabilities.ItemHandler.BLOCK);

    @Nullable
    private CasingMachine machine;
    private ItemStack processing = ItemStack.EMPTY;
    private int progress;
    @Nullable
    private LightRequirement currentLight;
    private LightSplit lightSplit = LightSplit.WHITE;
    private int activeTicks;
    private boolean active;

    public BasicMachineCasingBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.BASIC_MACHINE_CASING.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BasicMachineCasingBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        be.updateActive(be.isSpectroscope() ? be.split() : be.process(serverLevel));
        be.ejectLight(serverLevel);
        if (level.getGameTime() % EJECT_INTERVAL == 0) be.ejectItems(serverLevel);
    }

    private boolean isUsable(Wavelength wavelength) {
        if (isSpectroscope()) return LightSplit.of(wavelength) != null;
        return currentLight == null || currentLight.accepts(wavelength);
    }

    private boolean process(ServerLevel level) {
        ItemStack input = inventory.getStackInSlot(INPUT_SLOT);
        CasingMachine.Process process = findProcess(input);
        if (process == null) {
            progress = 0;
            currentLight = null;
            return false;
        }
        if (!processing.isEmpty() && !ItemStack.isSameItemSameComponents(processing, input)) progress = 0;
        processing = input.copyWithCount(1);

        int speed = countPropertyPanels();
        currentLight = process.light();
        if (input.getCount() < process.ingredientCount()) return false;
        if (!storeResult(process.result(), true) || !storage.consumeLight(currentLight, speed)) return false;
        progress += speed;
        if (progress >= process.time()) {
            progress = 0;
            storeResult(process.result(), false);
            inventory.setStackInSlot(INPUT_SLOT, input.copyWithCount(input.getCount() - process.ingredientCount()));
        }
        setChanged();
        return true;
    }

    private LightStorage createSplitLight() {
        return new LightStorage(CAPACITY, 0, MAX_EXTRACT) {
            @Override
            protected int getDisposableAmount() {
                return capacity;
            }

            @Override
            protected void onChanged() {
                setChanged();
            }
        };
    }

    private boolean split() {
        progress = 0;
        updateLightSplit();
        currentLight = lightSplit.requirement();
        if (getLightOutputs().size() != LightSplit.PARTS) return false;

        List<Wavelength> outputs = lightSplit.outputs();
        int space = IntStream.range(0, LightSplit.PARTS).map(i -> CAPACITY - splitLights.get(i).getLightStored(outputs.get(i))).max().orElse(0);
        int available = storage.getLightStored(lightSplit.input()) / LightSplit.PARTS;
        int split = Math.min(Math.min(available, space), SPLIT_PER_PANEL * countPropertyPanels());
        if (split <= 0 || !storage.consumeLight(currentLight, split)) return false;
        for (int i = 0; i < LightSplit.PARTS; i++) {
            splitLights.get(i).generateLight(outputs.get(i), split);
        }
        return true;
    }

    private void updateLightSplit() {
        LightSplit stored = storage.getLightStored() > 0 ? LightSplit.of(storage.getWavelength()) : null;
        if (stored == null || stored == lightSplit) return;
        lightSplit = stored;
        splitLights.forEach(LightStorage::clear);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean isSpectroscope() {
        return machine == CasingMachine.SPECTROSCOPE;
    }

    public List<Direction> getLightOutputs() {
        return Arrays.stream(Direction.values()).filter(direction -> getPanelType(direction) == PanelType.LIGHT_OUTPUT).toList();
    }

    public int getSplitIndex(Direction side) {
        List<Direction> outputs = getLightOutputs();
        return isSpectroscope() && outputs.size() == LightSplit.PARTS ? outputs.indexOf(side) : -1;
    }

    public LightSplit getLightSplit() {
        return lightSplit;
    }

    @Nullable
    private CasingMachine.Process findProcess(ItemStack stack) {
        return machine == null || level == null || stack.isEmpty() ? null : machine.find(level, stack);
    }

    private boolean storeResult(ItemStack result, boolean simulate) {
        ItemStack stored = inventory.getStackInSlot(OUTPUT_SLOT);
        int count = stored.getCount() + result.getCount();
        if (!stored.isEmpty() && (!ItemStack.isSameItemSameComponents(stored, result) || count > stored.getMaxStackSize())) return false;
        if (!simulate) inventory.setStackInSlot(OUTPUT_SLOT, result.copyWithCount(count));
        return true;
    }

    private int countPropertyPanels() {
        int count = 0;
        for (ItemStack stack : panels.values()) {
            PanelType type = PanelType.of(stack);
            if (type != null && type.isProperty()) count++;
        }
        return count;
    }

    private void updateActive(boolean worked) {
        activeTicks = worked ? ACTIVE_DURATION : Math.max(0, activeTicks - 1);
        if (active == activeTicks > 0) return;
        active = activeTicks > 0;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean isActive() {
        return active;
    }

    private void updateMachine() {
        machine = CasingMachine.of(panels.values().stream().map(PanelType::of).filter(Objects::nonNull).toList());
    }

    private void ejectLight(ServerLevel level) {
        int budget = MAX_EXTRACT;
        for (Direction direction : Direction.values()) {
            if (getPanelType(direction) != PanelType.LIGHT_OUTPUT) continue;
            ILightStorage target = adjacentLight.get(level, worldPosition, direction);
            if (target == null) continue;
            if (!isSpectroscope()) {
                budget -= LightTransfer.move(storage, target, budget);
            } else if (getSplitIndex(direction) >= 0) {
                LightTransfer.move(splitLights.get(getSplitIndex(direction)), target, MAX_EXTRACT);
            }
        }
    }

    private void ejectItems(ServerLevel level) {
        for (Direction direction : Direction.values()) {
            if (getPanelType(direction) != PanelType.ITEM_OUTPUT) continue;
            IItemHandler target = adjacentItems.get(level, worldPosition, direction);
            if (target != null) ejectItem(target);
        }
    }

    private void ejectItem(IItemHandler target) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.extractItem(slot, 1, true);
            if (!stack.isEmpty() && ItemHandlerHelper.insertItemStacked(target, stack, false).isEmpty()) {
                inventory.extractItem(slot, 1, false);
                return;
            }
        }
    }

    @Override
    @Nullable
    public ILightStorage getLightStorage(@Nullable Direction side) {
        if (side == null) return storage;
        PanelType type = getPanelType(side);
        if (type == PanelType.LIGHT_INPUT) return lightInput;
        if (type != PanelType.LIGHT_OUTPUT) return null;
        if (!isSpectroscope()) return lightOutput;
        int index = getSplitIndex(side);
        return index < 0 ? null : splitOutputs.get(index);
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        if (side == null) return inventory;
        PanelType type = getPanelType(side);
        if (type == PanelType.ITEM_INPUT) return itemInput;
        return type == PanelType.ITEM_OUTPUT ? itemOutput : null;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getPanel(Direction direction) {
        return panels.getOrDefault(direction, ItemStack.EMPTY);
    }

    @Nullable
    public PanelType getPanelType(Direction direction) {
        return PanelType.of(getPanel(direction));
    }

    public boolean insertPanel(Direction direction, ItemStack stack) {
        if (PanelType.of(stack) == null || !getPanel(direction).isEmpty()) return false;
        panels.put(direction, stack.copyWithCount(1));
        onPanelsChanged();
        return true;
    }

    public ItemStack removePanel(Direction direction) {
        ItemStack removed = panels.remove(direction);
        if (removed == null) return ItemStack.EMPTY;
        onPanelsChanged();
        return removed;
    }

    private void onPanelsChanged() {
        updateMachine();
        setChanged();
        if (level == null || level.isClientSide) return;
        invalidateCapabilities();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        ListTag slots = new ListTag();
        panels.forEach((direction, stack) -> {
            CompoundTag slot = new CompoundTag();
            slot.putInt("Direction", direction.ordinal());
            slot.put("Item", stack.save(registries));
            slots.add(slot);
        });
        tag.put("Slots", slots);
        tag.put("light", storage.serializeNBT(registries));
        CompoundTag splitTag = new CompoundTag();
        splitLights.forEach(light -> splitTag.merge(light.serializeNBT(registries)));
        tag.put("split_light", splitTag);
        tag.putString("split_input", lightSplit.input().id());
        tag.put("items", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        panels.clear();
        ListTag slots = tag.getList("Slots", Tag.TAG_COMPOUND);
        for (int i = 0; i < slots.size(); i++) {
            CompoundTag slot = slots.getCompound(i);
            Direction direction = Direction.from3DDataValue(slot.getInt("Direction"));
            ItemStack.parse(registries, slot.getCompound("Item")).ifPresent(stack -> panels.put(direction, stack));
        }
        updateMachine();
        storage.deserializeNBT(registries, tag.getCompound("light"));
        lightSplit = Wavelength.byId(tag.getString("split_input")).map(LightSplit::of).orElse(LightSplit.WHITE);
        CompoundTag splitTag = tag.getCompound("split_light");
        for (int i = 0; i < splitLights.size(); i++) {
            String id = lightSplit.outputs().get(i).id();
            CompoundTag lightTag = new CompoundTag();
            lightTag.putInt(id, splitTag.getInt(id));
            splitLights.get(i).deserializeNBT(registries, lightTag);
        }
        progress = tag.getInt("progress");
        active = tag.getBoolean("active");
        if (tag.contains("items")) inventory.deserializeNBT(registries, tag.getCompound("items"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveCustomOnly(registries);
        tag.putBoolean("active", active);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
