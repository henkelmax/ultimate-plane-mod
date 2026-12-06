package de.maxhenkel.plane.loottable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.maxhenkel.plane.entity.EntityPlaneSoundBase;
import de.maxhenkel.plane.item.ModItems;
import de.maxhenkel.plane.item.PlaneData;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;
import java.util.Set;

public class CopyPlaneData extends LootItemConditionalFunction.ContextUser {

    public static final MapCodec<CopyPlaneData> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).apply(instance, CopyPlaneData::new));

    protected CopyPlaneData(Optional<Holder<LootItemCondition>> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        Entity entity = context.getOptional(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof EntityPlaneSoundBase plane)) {
            return stack;
        }

        stack.set(ModItems.PLANE_DATA_COMPONENT, PlaneData.of(plane));

        if (plane.hasCustomName()) {
            stack.set(DataComponents.CUSTOM_NAME, plane.getCustomName());
        }

        return stack;
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction.ContextUser> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

}
