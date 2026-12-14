package pl.olafcio.javava.compiler.parts;

import org.jetbrains.annotations.NotNullByDefault;
import org.objectweb.asm.Type;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.parser.token.annotation.constant.*;

import java.util.List;

@NotNullByDefault
public interface CXConstant extends ICompiler, CXDescriptor {
    default Object compileConstant(_Constant constant) {
        return switch (constant) {
            case ArrayConstant array -> compileArrayConstant(array);
            case StringConstant string -> compileStringConstant(string);
            case IntConstant integer -> compileIntConstant(integer);
            case ByteConstant byt -> compileByteConstant(byt);
            case DoubleConstant doubl -> compileDoubleConstant(doubl);
            case FloatConstant flat -> compileFloatConstant(flat);
            case CharConstant chr -> compileCharConstant(chr);
            case LongConstant lng -> compileLongConstant(lng);
            case ShortConstant shor -> compileShortConstant(shor);
            case EnumConstant enm -> compileEnumConstant(enm);
            case TypeConstant typ -> compileTypeConstant(typ);
            default ->
                    throw new UnsupportedOperationException("[Missing Override] How to compile constant '%s'".formatted(constant));
        };
    }

    default Type compileTypeConstant(TypeConstant typ) {
        return Type.getType(compileDescriptor(typ.getTypeName()));
    }

    default byte compileByteConstant(ByteConstant byt) {
        return byt.getValue();
    }

    default short compileShortConstant(ShortConstant shor) {
        return shor.getValue();
    }

    default long compileLongConstant(LongConstant lng) {
        return lng.getValue();
    }

    default char compileCharConstant(CharConstant chr) {
        return chr.getValue();
    }

    default float compileFloatConstant(FloatConstant flat) {
        return flat.getValue();
    }

    default double compileDoubleConstant(DoubleConstant doubl) {
        return doubl.getValue();
    }

    default int compileIntConstant(IntConstant integer) {
        return integer.getValue();
    }

    default String compileStringConstant(StringConstant string) {
        return string.getValue();
    }

    default String[] compileEnumConstant(EnumConstant enm) {
        return new String[]{
                compileDescriptor(enm.getTypeName()),
                enm.getElement()
        };
    }

    default List<Object> compileArrayConstant(ArrayConstant array) {
        return array.getValue().stream().map(this::compileConstant).toList();
    }
}
