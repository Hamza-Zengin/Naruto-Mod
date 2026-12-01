package com.sekwah.narutomod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ChakraMetalBlock extends Block {

    public ChakraMetalBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0) {
            return;
        }
        Direction direction = Direction.getRandom(random);
        BlockPos relative = pos.relative(direction);
        if (!level.getBlockState(relative).isSolidRender()) {
            Direction.Axis axis = direction.getAxis();
            double dx = axis == Direction.Axis.X ? 0.5D + 0.5625D * direction.getStepX() : random.nextDouble();
            double dy = axis == Direction.Axis.Y ? 0.5D + 0.5625D * direction.getStepY() : random.nextDouble();
            double dz = axis == Direction.Axis.Z ? 0.5D + 0.5625D * direction.getStepZ() : random.nextDouble();
            SimpleParticleType particle = random.nextInt(4) == 0 ? ParticleTypes.END_ROD : ParticleTypes.GLOW;
            double vy = particle == ParticleTypes.END_ROD ? 0.015D : 0.01D;
            level.addParticle(particle, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz, 0.0D, vy, 0.0D);
        }
    }
}
