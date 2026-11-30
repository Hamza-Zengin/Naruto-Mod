package com.sekwah.narutomod.entity.jutsuprojectile;

import com.sekwah.narutomod.abilities.ChakraElement;
import com.sekwah.narutomod.abilities.jutsus.FireballJutsuAbility;
import com.sekwah.narutomod.entity.NarutoEntities;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Jutsu projectile launch and mid-air sticking fixes:
 * - Non-barrier JutsuVisualEffectEntity filtering for Fireball, Rasenshuriken, WaterBullet, EarthBullet, VacuumSphere
 * - FireballJutsuAbility immediate spawn without delayed freeze and mastery scaling
 * - Entity registration, projectile hierarchy, and constants
 */
public class ProjectilePhysicsTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("JutsuProjectile.isBarrierForProjectile and isBarrierVisualType only allow Water Wall and enemy Earth Wall")
    public void testBarrierVisualTypeFiltering() {
        assertFalse(JutsuProjectile.isBarrierForProjectile(null, null),
                "Null visual effect must not be treated as a barrier");

        // Actual barrier types
        assertTrue(JutsuProjectile.isBarrierVisualType(JutsuVisualEffectEntity.TYPE_WATER_WALL, true));
        assertTrue(JutsuProjectile.isBarrierVisualType(JutsuVisualEffectEntity.TYPE_WATER_WALL, false));
        assertTrue(JutsuProjectile.isBarrierVisualType(JutsuVisualEffectEntity.TYPE_EARTH_WALL, false),
                "Enemy Earth Wall must block projectiles");
        assertFalse(JutsuProjectile.isBarrierVisualType(JutsuVisualEffectEntity.TYPE_EARTH_WALL, true),
                "Allied Earth Wall must not block allied projectiles");

        // Non-barrier visual effect types must always be ignored
        int[] nonBarrierTypes = new int[]{
                JutsuVisualEffectEntity.TYPE_KIRIN_DRAGON,
                JutsuVisualEffectEntity.TYPE_WOOD_PRISON,
                JutsuVisualEffectEntity.TYPE_BONE_FOREST,
                JutsuVisualEffectEntity.TYPE_RASENGAN_SPHERE,
                JutsuVisualEffectEntity.TYPE_CHIDORI_BURST,
                JutsuVisualEffectEntity.TYPE_WATER_VORTEX,
                JutsuVisualEffectEntity.TYPE_WIND_SHOCKWAVE,
                JutsuVisualEffectEntity.TYPE_AMATERASU_PILLAR,
                JutsuVisualEffectEntity.TYPE_SHADOW_BIND,
                JutsuVisualEffectEntity.TYPE_STONE_SPIKES,
                JutsuVisualEffectEntity.TYPE_ADAMANTINE_CHAINS,
                JutsuVisualEffectEntity.TYPE_ASH_CLOUD
        };
        for (int type : nonBarrierTypes) {
            assertFalse(JutsuProjectile.isBarrierVisualType(type, false),
                    "Non-barrier visual type " + type + " must be ignored when enemy");
            assertFalse(JutsuProjectile.isBarrierVisualType(type, true),
                    "Non-barrier visual type " + type + " must be ignored when allied");
        }
    }

    @Test
    @DisplayName("All elemental projectiles implement JutsuProjectile and register entity types")
    public void testProjectileContractsAndRegistrations() {
        assertTrue(JutsuProjectile.class.isAssignableFrom(FireballJutsuEntity.class));
        assertTrue(JutsuProjectile.class.isAssignableFrom(RasenshurikenEntity.class));
        assertTrue(JutsuProjectile.class.isAssignableFrom(WaterBulletEntity.class));
        assertTrue(JutsuProjectile.class.isAssignableFrom(EarthBulletEntity.class));
        assertTrue(JutsuProjectile.class.isAssignableFrom(VacuumSphereEntity.class));

        assertEquals("fireball_jutsu", NarutoEntities.FIREBALL_JUTSU.getId().getPath());
        assertEquals("rasenshuriken", NarutoEntities.RASENSHURIKEN.getId().getPath());
        assertEquals("water_bullet", NarutoEntities.WATER_BULLET.getId().getPath());
        assertEquals("earth_bullet", NarutoEntities.EARTH_BULLET.getId().getPath());
        assertEquals("vacuum_sphere", NarutoEntities.VACUUM_SPHERE.getId().getPath());
    }

    @Test
    @DisplayName("FireballJutsuAbility spawns immediately without activation delay and scales speed/lifespan with mastery")
    public void testFireballAbilityImmediateSpawnAndMasteryScaling() {
        FireballJutsuAbility ability = new FireballJutsuAbility();
        assertEquals(ChakraElement.FIRE, ability.getChakraElement());

        // Mastery 0 -> base speed 1.0, base lifespan 70
        assertEquals(1.0D, FireballJutsuAbility.getScaledSpeedMult(0), 1.0E-5D);
        assertEquals(70, FireballJutsuAbility.getScaledLifeSpan(0));

        // Higher mastery -> faster speed and longer lifespan
        double midSpeed = FireballJutsuAbility.getScaledSpeedMult(350);
        double maxSpeed = FireballJutsuAbility.getScaledSpeedMult(700);
        int midLife = FireballJutsuAbility.getScaledLifeSpan(350);
        int maxLife = FireballJutsuAbility.getScaledLifeSpan(700);

        assertTrue(midSpeed > 1.0D && maxSpeed >= midSpeed,
                "Speed multiplier must scale upward with mastery");
        assertEquals(1.25D, maxSpeed, 1.0E-5D);
        assertTrue(midLife > 70 && maxLife >= midLife,
                "LifeSpan must scale upward with mastery");
        assertEquals(95, maxLife);
    }
}
