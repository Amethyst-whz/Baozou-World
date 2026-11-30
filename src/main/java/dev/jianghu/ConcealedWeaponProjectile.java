package dev.jianghu;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

final class ConcealedWeaponProjectile extends ThrowableItemProjectile {
    ConcealedWeaponProjectile(EntityType<? extends ConcealedWeaponProjectile> type, Level level) {
        super(type, level);
    }

    ConcealedWeaponProjectile(Level level, LivingEntity owner, ItemStack weapon) {
        super(BaozouWorld.CONCEALED_PROJECTILE.get(), owner, level);
        setItem(weapon);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!level().isClientSide() && getItem().getItem() instanceof ConcealedWeaponItem weapon) {
            hit.getEntity().hurt(damageSources().thrown(this, getOwner()), weapon.projectileDamage());
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= 100) {
            discard();
        }
    }
}
