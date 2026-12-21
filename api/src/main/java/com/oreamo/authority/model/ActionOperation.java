package com.oreamo.authority.model;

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
public class ActionOperation extends OperationAuthor {

    @Valid
    private List<ActionSave> actionSaves;

    @Valid
    private List<ActionUpdate> actionUpdates;

    @Valid
    private List<ActionArchive> actionArchives;

    public boolean hasSaveTargets() {
        return !CollectionUtils.isEmpty(actionSaves);
    }

    public boolean hasUpdateTargets() {
        return !CollectionUtils.isEmpty(actionUpdates);
    }

    public boolean hasArchiveTargets() {
        return !CollectionUtils.isEmpty(actionArchives);
    }

    @Override
    public void setAuthor(String author) {
        super.setAuthor(author);

        if (hasSaveTargets()) {
            actionSaves.forEach(actionSave -> actionSave.setAuthor(author));
        }

        if (hasUpdateTargets()) {
            actionUpdates.forEach(actionUpdate -> actionUpdate.setAuthor(author));
        }

        if (hasArchiveTargets()) {
            actionArchives.forEach(actionArchive -> actionArchive.setAuthor(author));
        }
    }
}
