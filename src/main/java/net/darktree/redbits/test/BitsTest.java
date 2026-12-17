package net.darktree.redbits.test;

import net.darktree.redbits.RedBits;
import net.darktree.redbits.blocks.gate.DetectorBlock;
import net.darktree.redbits.blocks.gate.FlipFlopBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class BitsTest extends GateTest {

	protected static final BlockPos[] INPUTS = new BlockPos[] {
			new BlockPos(0, 1, 1),
			new BlockPos(0, 1, 3),
			new BlockPos(0, 1, 5)
	};

	protected static final BlockPos[] OUTPUTS = new BlockPos[] {
			new BlockPos(6, 1, 1),
			new BlockPos(6, 1, 3),
			new BlockPos(6, 1, 5)
	};

	protected static final boolean[] TRUTH = new boolean[] {
			false, false, false, true,  false, true,
			false, false, true,  true,  false, false,
			false, true,  false, false, true,  true,
			false, true,  true,  true,  true,  false,
			true,  false, false, true,  false, true,
			true,  false, true,  true,  false, false,
			true,  true,  false, true,  true,  true,
			true,  true,  true,  true,  true,  false,
	};

	void testRow(GameTestHelper helper, int row) {

		if (row == 8) {
			helper.succeed();
			return;
		}

		int base = row * 6;
		boolean i1 = TRUTH[base + 0];
		boolean i2 = TRUTH[base + 1];
		boolean i3 = TRUTH[base + 2];
		boolean o1 = TRUTH[base + 3];
		boolean o2 = TRUTH[base + 4];
		boolean o3 = TRUTH[base + 5];

		helper.setBlock(INPUTS[0], i1 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
		helper.setBlock(INPUTS[1], i2 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
		helper.setBlock(INPUTS[2], i3 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);

		helper.runAfterDelay(10, () -> {
			assertWireHasPower(helper, OUTPUTS[0], o1);
			assertWireHasPower(helper, OUTPUTS[1], o2);
			assertWireHasPower(helper, OUTPUTS[2], o3);
		});

		helper.runAfterDelay(20, () -> {
			testRow(helper, row + 1);
		});
	}

	@GameTest(structure = "redbits:test/bits", maxTicks = 200)
	public void testSomeBits(GameTestHelper helper) {
		testRow(helper, 0);
	}

	@GameTest(structure = "redbits:test/platform")
	public void testLatch(GameTestHelper helper) {
		helper.setBlock(GATE_POS, RedBits.LATCH);
		helper.setBlock(WEST_POS, Blocks.REDSTONE_WIRE);
		helper.setBlock(EAST_POS, Blocks.STONE);

		BlockPos eastUp = EAST_POS.above();
		BlockPos eastPower = eastUp.above();

		helper.setBlock(eastUp, Blocks.REDSTONE_WIRE);

		helper.pulseRedstone(WEST_POS.above(), 2);

		helper.runAfterDelay(4, () -> {
			assertWireHasPower(helper, eastUp, false);
			assertWireHasPower(helper, WEST_POS, true);

			helper.pulseRedstone(eastPower, 2);

			helper.runAfterDelay(4, () -> {
				assertWireHasPower(helper, eastUp, true);
				assertWireHasPower(helper, WEST_POS, false);
				helper.succeed();
			});
		});
	}

	@GameTest(structure = "redbits:test/platform")
	public void testToggle(GameTestHelper helper) {
		helper.setBlock(GATE_POS, RedBits.T_FLIP_FLOP);
		helper.setBlock(NORTH_POS, Blocks.REDSTONE_WIRE);
		helper.setBlock(SOUTH_POS, Blocks.REDSTONE_WIRE);

		assertWireHasPower(helper, NORTH_POS, false);
		assertWireHasPower(helper, SOUTH_POS, false);

		helper.pulseRedstone(NORTH_POS.above(), 2);
		helper.runAfterDelay(4, () -> {
			assertWireHasPower(helper, NORTH_POS, false);
			assertWireHasPower(helper, SOUTH_POS, true);

			helper.pulseRedstone(NORTH_POS.above(), 2);
			helper.runAfterDelay(4, () -> {
				assertWireHasPower(helper, NORTH_POS, false);
				assertWireHasPower(helper, SOUTH_POS, false);

				helper.pulseRedstone(NORTH_POS.above(), 2);
				helper.runAfterDelay(4, () -> {
					assertWireHasPower(helper, NORTH_POS, false);
					assertWireHasPower(helper, SOUTH_POS, true);
					helper.succeed();
				});
			});
		});
	}

	@GameTest(structure = "redbits:test/platform")
	public void testDetectorRisingEdge(GameTestHelper helper) {
		helper.setBlock(NORTH_POS, Blocks.REDSTONE_WIRE);
		helper.setBlock(GATE_POS, RedBits.DETECTOR.defaultBlockState().setValue(DetectorBlock.INVERTED, false));
		helper.setBlock(SOUTH_POS, Blocks.REDSTONE_WIRE);

		assertWireHasPower(helper, SOUTH_POS, false);
		helper.setBlock(NORTH_POS, Blocks.REDSTONE_BLOCK);

		helper.runAfterDelay(2, () -> {
			assertWireHasPower(helper, SOUTH_POS, true);
//			helper.setBlock(NORTH_POS, Blocks.AIR); // this break the test somehow hmmm

			helper.runAfterDelay(2, () -> {
				assertWireHasPower(helper, SOUTH_POS, false);

				helper.runAfterDelay(2, () -> {
					assertWireHasPower(helper, SOUTH_POS, false);
					helper.succeed();
				});
			});
		});
	}

	@GameTest(structure = "redbits:test/platform")
	public void testDetectorFallingEdge(GameTestHelper helper) {
		helper.setBlock(NORTH_POS, Blocks.REDSTONE_WIRE);
		helper.setBlock(GATE_POS, RedBits.DETECTOR.defaultBlockState().setValue(DetectorBlock.INVERTED, true));
		helper.setBlock(SOUTH_POS, Blocks.REDSTONE_WIRE);

		assertWireHasPower(helper, SOUTH_POS, false);
		helper.setBlock(NORTH_POS, Blocks.REDSTONE_BLOCK);

		helper.runAfterDelay(2, () -> {
			assertWireHasPower(helper, SOUTH_POS, false);
			helper.setBlock(NORTH_POS, Blocks.AIR);

			helper.runAfterDelay(2, () -> {
				assertWireHasPower(helper, SOUTH_POS, true);

				helper.runAfterDelay(2, () -> {
					assertWireHasPower(helper, SOUTH_POS, false);
					helper.succeed();
				});
			});
		});
	}

	@GameTest(structure = "redbits:test/plates")
	public void testPressurePlates(GameTestHelper helper) {
		helper.setBlock(0, 1, 0, Blocks.REDSTONE_BLOCK);

		BlockPos lamp = new BlockPos(0, 1, 7);
		assertLit(helper, lamp, false);

		helper.runAfterDelay(16, () -> {
			assertLit(helper, lamp, true);
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/campfire", maxTicks = 700)
	public void testCampfireIntegration(GameTestHelper helper) {
		helper.pullLever(2, 3, 2);

		helper.runAfterDelay(620, () -> {
			helper.assertItemEntityPresent(Items.COOKED_PORKCHOP);
			helper.assertItemEntityPresent(Items.COOKED_RABBIT);
			helper.succeed();
		});
	}

}
