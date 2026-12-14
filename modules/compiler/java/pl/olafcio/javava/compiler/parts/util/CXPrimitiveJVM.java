package pl.olafcio.javava.compiler.parts.util;

import org.objectweb.asm.Opcodes;
import pl.olafcio.javava.compiler.ICompiler;

public interface CXPrimitiveJVM extends ICompiler {
    default int loadOf(String descriptor) {
        return descriptor.equals("J") ? Opcodes.LLOAD :
               descriptor.equals("F") ? Opcodes.FLOAD :
               descriptor.equals("D") ? Opcodes.DLOAD :
               descriptor.length() == 1 ? Opcodes.ILOAD :
                                          Opcodes.ALOAD;
    }
    //Todo array bullshit.

    default int storeOf(String descriptor) {
        return descriptor.equals("J") ? Opcodes.LSTORE :
               descriptor.equals("F") ? Opcodes.FSTORE :
               descriptor.equals("D") ? Opcodes.DSTORE :
               descriptor.length() == 1 ? Opcodes.ISTORE :
                                          Opcodes.ASTORE;
    }

    default int returnOf(String descriptor) {
        return descriptor.equals("J") ? Opcodes.LRETURN :
               descriptor.equals("F") ? Opcodes.FRETURN :
               descriptor.equals("D") ? Opcodes.DRETURN :
               descriptor.length() == 1 ? Opcodes.IRETURN :
                                          Opcodes.ARETURN;
    }
}
