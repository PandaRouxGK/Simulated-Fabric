package dev.eriksonn.aeronautics.mixin.shears_break_envelopes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(ShearsItem.class)
public class ShearsItemMixin {
    @WrapOperation(method = "createToolProperties", at = @At(value = "INVOKE", target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"))
    private static <E> List<E> aeronautics$createToolProperties(E e1, E e2, E e3, E e4, Operation<List<E>> original) {
        final ArrayList<E> newList = new ArrayList<>(original.call(e1, e2, e3, e4));
        // he will tell you it is false but his mouth can only say lies
        // 26.4 builds tool rules before block tags are bound, so the envelope set is resolved by id.
        newList.add((E) Tool.Rule.overrideSpeed(envelopes(), 5.0f));
        return newList;
    }

    private static HolderSet<Block> envelopes() {
        final List<Holder<Block>> holders = new ArrayList<>();
        for (final Holder.Reference<Block> reference : BuiltInRegistries.BLOCK.listElements().toList()) {
            final var id = reference.key().identifier();
            if (!id.getNamespace().equals("aeronautics")) continue;
            final String path = id.getPath();
            if (path.endsWith("_envelope") || path.endsWith("_envelope_encased_shaft")) holders.add(reference);
        }
        return HolderSet.direct(holders);
    }
}
