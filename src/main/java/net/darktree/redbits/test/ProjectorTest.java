package net.darktree.redbits.test;

import net.darktree.redbits.blocks.EmitterBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ProjectorTest extends GateTest {

	protected static final BlockPos EMITTER_POS = new BlockPos(0, 1, 1);
	protected static final BlockPos PROJECTOR_POS = EMITTER_POS.east(2);
	protected static final BlockPos[] NODES = new BlockPos[6];

	static {
		for (int i = 0; i < 6; i ++) {
			NODES[i] = EMITTER_POS.east(3 * (i + 1));
		}
	}

	private static void assertNodes(GameTestHelper helper, int active) {
		for (int i = 0; i < NODES.length; i ++) {
			helper.assertBlockProperty(NODES[i], BlockStateProperties.POWER, i == active ? 15 : 0);
		}
	}

	private void setProjectorPower(GameTestHelper helper, int power) {
		helper.setBlock(EMITTER_POS, helper.getBlockState(EMITTER_POS).setValue(EmitterBlock.POWER, power));
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorSmokeTest(GameTestHelper helper) {
		setProjectorPower(helper, 15);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, 5);
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorDisabledWhenOff(GameTestHelper helper) {
		setProjectorPower(helper, 0);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, -1); // none
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorChangePowerTo12(GameTestHelper helper) {
		setProjectorPower(helper, 12);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, 4);
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorChangePowerTo11(GameTestHelper helper) {
		setProjectorPower(helper, 11);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, -1); // none
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorChangePowerTo3(GameTestHelper helper) {
		setProjectorPower(helper, 3);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, 1);
			helper.succeed();
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorSwitchPowerLevel(GameTestHelper helper) {
		setProjectorPower(helper, 6);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, 2);
			setProjectorPower(helper, 12);

			helper.runAfterDelay(4, () -> {
				assertNodes(helper, 4);
				helper.succeed();
			});
		});
	}

	@GameTest(structure = "redbits:test/projector")
	public void projectorRemoveActive(GameTestHelper helper) {
		setProjectorPower(helper, 6);

		helper.runAfterDelay(4, () -> {
			assertNodes(helper, 2);
			helper.setBlock(PROJECTOR_POS, Blocks.AIR);

			helper.runAfterDelay(4, () -> {
				assertNodes(helper, -1); // none
				helper.succeed();
			});
		});
	}

}
