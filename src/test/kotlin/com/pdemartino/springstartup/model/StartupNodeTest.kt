package com.pdemartino.springstartup.model

import com.pdemartino.springstartup.testutils.randomStartupNode
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue


class StartupNodeTest {
    private val durationDiffTolerance = 1e-4

    @Test
    fun testTreeDurationEqualToStepDurationOnLeaves() {
        // given
        val leaf = randomStartupNode()
        // when-then
        assertEquals(leaf.treeDuration, leaf.stepDuration, "Tree Duration should be equal to step duration on leaves")
    }

    @Test
    fun testStepDurationIsCorrect2Levels() {
        // given
        val leaves = listOf(randomStartupNode(), randomStartupNode())
        val expectedStepDuration = abs(Random.nextFloat())
        val root = randomStartupNode(durationInSecs = leaves.map { it.treeDuration }.sum() + expectedStepDuration)
        leaves.forEach { root.addChild(it) }

        // when then
        assertTrue (abs(expectedStepDuration - root.stepDuration) < durationDiffTolerance, "Step duration is wrong")
    }

}
