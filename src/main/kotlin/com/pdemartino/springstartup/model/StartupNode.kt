package com.pdemartino.springstartup.model

class StartupNode (
    val id: Int,
    val name: String,
    val treeDuration: Float,
    val beanName: String? = ""
) {

    private val stringCutoffLength=100
    val children: MutableList<StartupNode> = mutableListOf()
    val fullName get() = name + if (beanName.isNullOrEmpty()) "" else ":${beanName}"
    val stepDuration get() = treeDuration - children.map { it.treeDuration }.sum()

    fun addChild(node: StartupNode) {
        children.add(node)
    }

    fun isLeaf() = children.isEmpty()

    private fun doRecursive(function: (node: StartupNode, level: Int) -> Unit, level: Int) {
        function(this, level)
        this.children.forEach{it.doRecursive(function, level + 1)}
    }

    override fun toString(): String {
        val stringBuffer = mutableListOf<String>()
        val printableName =
            if (fullName.length > stringCutoffLength)
                "..." + fullName.subSequence(fullName.length - stringCutoffLength, fullName.length)
            else
                fullName

        stringBuffer.add("[${id}]${printableName}")
        stringBuffer.add("t:${stepDuration}")
        if (!isLeaf()) {
            stringBuffer.add("∑t:${treeDuration}s")
        }

        return stringBuffer.joinToString(" - ")
    }
}
