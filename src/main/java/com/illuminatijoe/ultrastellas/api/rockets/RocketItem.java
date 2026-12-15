package com.illuminatijoe.ultrastellas.api.rockets;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RocketItem extends Item {
    private final RocketType type;

    public RocketItem(Properties properties, RocketType type) {
        super(properties);
        this.type = type;
    }

    public RocketType getRocketType() {
        return type;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        if (context.getClickedFace() != Direction.UP) {
            tell(player, "Place the rocket on top of a block.");
            return InteractionResult.FAIL;
        }

        RocketEntity rocket = type.entityType().create(level);
        if (rocket == null) {
            return InteractionResult.FAIL;
        }

        BlockPos pos = context.getClickedPos().above();
        rocket.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player != null ? player.getYRot() : 0.0F, 0.0F);

        if (!level.noCollision(rocket)) {
            tell(player, "Not enough space for the rocket.");
            return InteractionResult.FAIL;
        }

        CompoundTag tag = context.getItemInHand().getTag();
        if (tag != null && tag.contains("fuel")) {
            rocket.loadFuel(tag.getCompound("fuel"));
        }

        level.addFreshEntity(rocket);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private static void tell(Player player, String message) {
        if (player != null) {
            player.displayClientMessage(Component.literal(message), true);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> lines, @NotNull TooltipFlag flag) {
        String key = getDescriptionId() + ".tooltip";
        if (Language.getInstance().has(key)) {
            lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }
}
