package com.lucasmellof.ae2filters.attribute.list;

import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record ContainedFluidAttribute(Fluid fluid) implements FilterAttribute {

    public static final MapCodec<ContainedFluidAttribute> MAP_CODEC = BuiltInRegistries.FLUID.byNameCodec().fieldOf("value")
            .xmap(ContainedFluidAttribute::new, ContainedFluidAttribute::fluid);

    public static Stream<ContainedFluidAttribute> of(AEKey key) {
        return fluidsIn(key).distinct().map(ContainedFluidAttribute::new);
    }

    private static Stream<Fluid> fluidsIn(AEKey key) {
        if (!(key instanceof AEItemKey item)) {
            return Stream.empty();
        }
        var handler = ItemAccess.forStack(item.toStack()).getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) {
            return Stream.empty();
        }
        return Stream.iterate(0, tank -> tank < handler.size(), tank -> tank + 1)
                .map(handler::getResource)
                .filter(stack -> !stack.isEmpty())
                .map(FluidResource::getFluid);
    }

    @Override
    public AttributeType type() {
        return AttributeType.CONTAINED_FLUID;
    }

    @Override
    public boolean matches(AEKey key) {
        return fluidsIn(key).anyMatch(fluid::equals);
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.contained_fluid", FluidResource.of(fluid).getHoverName());
    }
}
