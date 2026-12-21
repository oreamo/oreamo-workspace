package com.oreamo.code.model;

import java.util.List;

import jakarta.validation.Valid;

import com.oreamo.common.model.OperationAuthor;

import org.springframework.util.CollectionUtils;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommonCodeOperation extends OperationAuthor {

    @Valid
    private List<CommonCodeSave> commonCodeSaves;

    @Valid
    private List<CommonCodeUpdate> commonCodeUpdates;

    @Valid
    private List<CommonCodeArchive> commonCodeArchives;

    public boolean hasSaveTargets() {
        return !CollectionUtils.isEmpty(commonCodeSaves);
    }

    public boolean hasUpdateTargets() {
        return !CollectionUtils.isEmpty(commonCodeUpdates);
    }

    public boolean hasArchiveTargets() {
        return !CollectionUtils.isEmpty(commonCodeArchives);
    }

    @Override
    public void setAuthor(String author) {
        super.setAuthor(author);

        if (hasSaveTargets()) {
            commonCodeSaves.forEach(commonCodeSave -> commonCodeSave.setAuthor(author));
        }

        if (hasUpdateTargets()) {
            commonCodeUpdates.forEach(commonCodeUpdate -> commonCodeUpdate.setAuthor(author));
        }

        if (hasArchiveTargets()) {
            commonCodeArchives.forEach(commonCodeArchive -> commonCodeArchive.setAuthor(author));
        }
    }
}
