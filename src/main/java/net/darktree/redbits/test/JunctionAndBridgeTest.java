package net.darktree.redbits.test;

import net.darktree.redbits.RedBits;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class JunctionAndBridgeTest extends GateTest {

    private static void placeGateWithLamp(GameTestHelper helper, Block gate) {
        GateTest.placeGate(helper, gate);
        helper.setBlock(ABOVE_POS, Blocks.STONE);
        helper.setBlock(ABOVE_POS.above(), Blocks.REDSTONE_WIRE);
    }

    private static void assertGateSidesNow(GameTestHelper helper, int north, int south, int west, int east, boolean lit) {
        GateTest.assertGateSidesNow(helper, north, south, west, east);
        assertPowerLevel(helper, ABOVE_POS.above(), lit ? 15 : 0);
    }

    private static void assertGateSidesAtTick(GameTestHelper helper, int tick, int north, int south, int west, int east, boolean lit) {
        helper.runAfterDelay(tick, () -> assertGateSidesNow(helper, north, south, west, east, lit));
    }

    private static void assertGateSides(GameTestHelper helper, int north, int south, int west, int east, boolean lit) {
        assertGateSidesAtTick(helper, 2, north, south, west, east, lit);
        helper.runAfterDelay(4, helper::succeed);
    }

    // Junction

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionGateTestNorth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        helper.setBlock(NORTH_POS.north(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 15, 15, 0, 0, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionGateTestSouth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        helper.setBlock(SOUTH_POS.south(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 15, 15, 0, 0, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionGateTestWest(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        helper.setBlock(WEST_POS.west(), Blocks.REDSTONE_BLOCK);
        assertGateSidesAtTick(helper, 1, 0, 0, 15, 0, false);
        assertGateSides(helper, 0, 0, 15, 15, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionGateTestEast(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        helper.setBlock(EAST_POS.east(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 0, 0, 15, 15, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionGateTestEastNorth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        helper.setBlock(EAST_POS.east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(NORTH_POS.north(), Blocks.REDSTONE_BLOCK);
        assertGateSidesAtTick(helper, 1, 15, 0, 0, 15, false);
        assertGateSides(helper, 15, 15, 15, 15, true);
    }

    // Bridge

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeGateTestNorth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        helper.setBlock(NORTH_POS.north(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 15, 15, 0, 0, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeGateTestSouth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        helper.setBlock(SOUTH_POS.south(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 15, 15, 0, 0, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeGateTestWest(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        helper.setBlock(WEST_POS.west(), Blocks.REDSTONE_BLOCK);
        assertGateSidesAtTick(helper, 1, 0, 0, 15, 0, false);
        assertGateSides(helper, 0, 0, 15, 15, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeGateTestEast(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        helper.setBlock(EAST_POS.east(), Blocks.REDSTONE_BLOCK);
        assertGateSides(helper, 0, 0, 15, 15, false);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeGateTestEastNorth(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        helper.setBlock(EAST_POS.east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(NORTH_POS.north(), Blocks.REDSTONE_BLOCK);
        assertGateSidesAtTick(helper, 1, 15, 0, 0, 15, false);
        assertGateSides(helper, 15, 15, 15, 15, false);
    }

    // Switch Backs

    private void testSwitchBack(GameTestHelper helper, boolean lit) {
        helper.setBlock(EAST_POS.east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(SOUTH_POS.south(), Blocks.REDSTONE_BLOCK);

        assertGateSidesAtTick(helper, 1, 0, 15, 0, 15, false);
        helper.runAfterDelay(2, () -> {
            assertGateSidesNow(helper, 15, 15, 15, 15, lit);

            helper.setBlock(NORTH_POS.north(), Blocks.REDSTONE_BLOCK);
            helper.setBlock(SOUTH_POS.south(), Blocks.AIR);

            helper.runAfterDelay(1, () -> {
                assertGateSidesNow(helper, 15, 0, 15, 15, lit);
            });

            helper.runAfterDelay(2, () -> {
                assertGateSidesNow(helper, 15, 0, 15, 15, false);
            });

            helper.runAfterDelay(3, () -> {
                assertGateSidesNow(helper, 15, 0, 15, 15, false);
            });

            helper.runAfterDelay(4, () -> {
                assertGateSidesNow(helper, 15, 15, 15, 15, lit);
                helper.succeed();
            });
        });
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleJunctionSwitchBack(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.JUNCTION);
        testSwitchBack(helper, true);
    }

    @GameTest(structure = "redbits:test/platform")
    public void simpleBridgeSwitchBack(GameTestHelper helper) {
        placeGateWithLamp(helper, RedBits.BRIDGE);
        testSwitchBack(helper, false);
    }

}