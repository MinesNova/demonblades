package com.example.demonblades;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** A katana-style sword with a right-click "breathing" ability. */
public class BreathingBladeItem extends SwordItem {
    public enum Style { WATER, FLAME, THUNDER, WIND }

    private final Style style;

    public BreathingBladeItem(Style style, Settings settings) {
        super(BladeMaterial.INSTANCE, 3, -2.0f, settings);
        this.style = style;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerWorld sw = (ServerWorld) world;
        int cooldown;

        switch (style) {
            case WATER -> {   // flowing dash that slashes everything in the path
                dashSlash(sw, user, 1.6, 8f, ParticleTypes.SPLASH, SoundEvents.ENTITY_PLAYER_SPLASH, null);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0));
                cooldown = 80;
            }
            case FLAME -> {   // burning shockwave around the user
                burst(sw, user, 4.5, 7f, ParticleTypes.FLAME, SoundEvents.ITEM_FIRECHARGE_USE, 6, 0f);
                cooldown = 100;
            }
            case THUNDER -> { // lightning-fast dash, bolts strike what you cut
                dashSlash(sw, user, 2.4, 10f, ParticleTypes.ELECTRIC_SPARK, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, sw);
                cooldown = 120;
            }
            default -> {      // wind: knockback storm + speed boost
                burst(sw, user, 5.0, 5f, ParticleTypes.CLOUD, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0, 1.6f);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, 2));
                cooldown = 90;
            }
        }
        user.getItemCooldownManager().set(this, cooldown);
        stack.damage(2, user, p -> p.sendToolBreakStatus(hand));
        return TypedActionResult.success(stack, false);
    }

    private void dashSlash(ServerWorld w, PlayerEntity user, double power, float dmg,
                           ParticleEffect particle, SoundEvent sound, ServerWorld lightning) {
        Vec3d look = user.getRotationVec(1f);
        user.setVelocity(look.x * power, Math.max(look.y * power * 0.5, 0.15), look.z * power);
        user.velocityModified = true;
        user.fallDistance = 0;
        w.playSound(null, user.getBlockPos(), sound, SoundCategory.PLAYERS, 1f, 1f);
        Box box = user.getBoundingBox().stretch(look.multiply(6)).expand(1.5);
        for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, t -> t != user && t.isAlive())) {
            e.damage(w.getDamageSources().playerAttack(user), dmg);
            if (lightning != null) {
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(lightning);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(e.getPos());
                    bolt.setCosmetic(true);
                    lightning.spawnEntity(bolt);
                }
            }
        }
        w.spawnParticles(particle, user.getX(), user.getY() + 1, user.getZ(), 40, 0.6, 0.6, 0.6, 0.15);
    }

    private void burst(ServerWorld w, PlayerEntity user, double radius, float dmg,
                       ParticleEffect particle, SoundEvent sound, int fireSeconds, float knockback) {
        w.playSound(null, user.getBlockPos(), sound, SoundCategory.PLAYERS, 1f, 0.8f);
        Box box = user.getBoundingBox().expand(radius);
        for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, t -> t != user && t.isAlive())) {
            e.damage(w.getDamageSources().playerAttack(user), dmg);
            if (fireSeconds > 0) e.setOnFireFor(fireSeconds);
            if (knockback > 0) {
                Vec3d away = e.getPos().subtract(user.getPos()).normalize();
                e.addVelocity(away.x * knockback, 0.5, away.z * knockback);
                e.velocityModified = true;
            }
        }
        w.spawnParticles(particle, user.getX(), user.getY() + 1, user.getZ(), 120, radius / 2, 0.5, radius / 2, 0.1);
    }

    /** "Demon-bane": undead mobs are weakened and revealed on a normal hit. */
    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.getGroup() == EntityGroup.UNDEAD) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
            target.setOnFireFor(3);
        }
        return super.postHit(stack, target, attacker);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext ctx) {
        tooltip.add(Text.translatable("tooltip.demonblades." + style.name().toLowerCase()).formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.demonblades.bane").formatted(Formatting.GRAY));
    }
}
