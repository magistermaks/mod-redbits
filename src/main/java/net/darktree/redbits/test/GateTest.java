package net.darktree.redbits.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class GateTest {

    protected static final BlockPos GATE_POS = new BlockPos(3, 1, 3);
    protected static final BlockPos ABOVE_POS = GATE_POS.above();
    protected static final BlockPos NORTH_POS = GATE_POS.north();
    protected static final BlockPos SOUTH_POS = GATE_POS.south();
    protected static final BlockPos WEST_POS = GATE_POS.west();
    protected static final BlockPos EAST_POS = GATE_POS.east();

    protected static void assertPowerLevel(GameTestHelper helper, BlockPos pos, int expected) {
        helper.assertBlockProperty(pos, BlockStateProperties.POWER, level -> level == expected, Component.literal("Expected power equal " + expected));
    }

    protected static void assertWireHasPower(GameTestHelper helper, BlockPos pos, boolean powered) {
        helper.assertBlockProperty(pos, BlockStateProperties.POWER, level -> powered ? (level > 0) : (level == 0), Component.literal(powered ? "Expected powered" : "Expected unpowered"));
    }

    protected static void assertPowered(GameTestHelper helper, BlockPos pos, boolean powered) {
        helper.assertBlockProperty(pos, BlockStateProperties.POWERED, powered);
    }

    protected static void assertLit(GameTestHelper helper, BlockPos pos, boolean powered) {
        helper.assertBlockProperty(pos, BlockStateProperties.LIT, powered);
    }

    protected static void placeGate(GameTestHelper helper, Block gate) {
        helper.setBlock(GATE_POS, gate);
        helper.setBlock(NORTH_POS, Blocks.REDSTONE_WIRE);
        helper.setBlock(SOUTH_POS, Blocks.REDSTONE_WIRE);
        helper.setBlock(WEST_POS, Blocks.REDSTONE_WIRE);
        helper.setBlock(EAST_POS, Blocks.REDSTONE_WIRE);
    }

    protected static void assertGateSidesNow(GameTestHelper helper, int north, int south, int west, int east) {
        assertPowerLevel(helper, SOUTH_POS, south);
        assertPowerLevel(helper, NORTH_POS, north);
        assertPowerLevel(helper, WEST_POS, west);
        assertPowerLevel(helper, EAST_POS, east);
    }

}
