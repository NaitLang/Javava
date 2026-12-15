package pl.olafcio.javava.parser.parts.member;

import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.parts.annotation.PXConstant;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.members.RecordComponent;

public interface PXRecordComponent extends IParser, PXPremature, PXVisibility, PXTypeUse, PXConstant {
    default RecordComponent handleRecordComponent(PrematureMember member) {
        if (member.visibility() != Visibility.PACKAGE_PRIVATE)
            addError("Record component may not have a visibility set");

        member.setType(handleTypeUsePostfix(member.type()));

        if (!member.generics().isEmpty())
            addError("Record component may not have generics");

        try (
                // This looks fucking ugly vro
                final var __ = member.restrictKeywords()
        ) {
            return new RecordComponent(member.name(),
                                       member.type(),
                                       member.annotations());
        }
    }
}
