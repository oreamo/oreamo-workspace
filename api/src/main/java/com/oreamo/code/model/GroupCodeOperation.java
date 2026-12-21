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
public class GroupCodeOperation extends OperationAuthor {

    @Valid
    private List<GroupCodeSave> groupCodeSaves;

    @Valid
    private List<GroupCodeUpdate> groupCodeUpdates;

    @Valid
    private List<GroupCodeArchive> groupCodeArchives;

    public boolean hasSaveTargets() {
        return !CollectionUtils.isEmpty(groupCodeSaves);
    }

    public boolean hasUpdateTargets() {
        return !CollectionUtils.isEmpty(groupCodeUpdates);
    }

    public boolean hasArchiveTargets() {
        return !CollectionUtils.isEmpty(groupCodeArchives);
    }

    @Override
    public void setAuthor(String author) {
        super.setAuthor(author);

        if (hasSaveTargets()) {
            groupCodeSaves.forEach(groupCodeSave -> groupCodeSave.setAuthor(author));
        }

        if (hasUpdateTargets()) {
            groupCodeUpdates.forEach(groupCodeUpdate -> groupCodeUpdate.setAuthor(author));
        }

        if (hasArchiveTargets()) {
            groupCodeArchives.forEach(groupCodeArchive -> groupCodeArchive.setAuthor(author));
        }
    }
}
