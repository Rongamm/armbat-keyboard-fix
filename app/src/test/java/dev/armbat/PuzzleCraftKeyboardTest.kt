package dev.armbat

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.*
import org.junit.Test

class PuzzleCraftKeyboardTest {
    private val builder = "Landroid/app/AlertDialog\$Builder;"
    private val view = "Landroid/view/View;"
    private val setView = ImmutableMethodReference(builder, "setView", listOf(view), builder)

    @Test fun rewritesExactVillageDialogCall() {
        val source = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 1, 2, 0, 0, 0, setView)
        val rewritten = GuestDex.puzzleCraftDialog(source)!!
        assertEquals(Opcode.INVOKE_STATIC, rewritten.opcode)
        val ref = (rewritten as ReferenceInstruction).reference as MethodReference
        assertEquals("Ldev/armbat/GuestDex;", ref.definingClass)
        assertEquals("setPuzzleCraftView", ref.name)
        assertEquals(listOf(builder, view), ref.parameterTypes.map { it.toString() })
        assertEquals(builder, ref.returnType)
    }

    @Test fun rewritesRangeCallAndLeavesResourceOverloadAlone() {
        val range = ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 3, 2, setView)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, GuestDex.puzzleCraftDialog(range)!!.opcode)
        val other = ImmutableMethodReference(builder, "setView", listOf("I"), builder)
        val source = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 1, 2, 0, 0, 0, other)
        assertNull(GuestDex.puzzleCraftDialog(source))
    }
}
