package com.oreamo.authority;

import java.util.List;
import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionDelete;
import com.oreamo.authority.model.ActionOperation;
import com.oreamo.authority.model.ActionSave;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.authority.model.ActionUpdate;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.menu.MenuService;
import com.oreamo.menu.model.Menu;
import com.oreamo.menu.model.MenusSearch;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActionService {

    private final ActionRepository actionRepository;

    private final MenuService menuService;

    public ActionService(ActionRepository actionRepository, @Lazy MenuService menuService) {
        this.actionRepository = actionRepository;
        this.menuService = menuService;
    }

    @Transactional(readOnly = true)
    public Page<Action> getActions(ActionsSearch actionsSearch) {
        actionsSearch.validatePageable();
        return actionRepository.selectActions(actionsSearch);
    }

    @Transactional(readOnly = true)
    public List<RoleAction> getRoleActions(ActionsSearch actionsSearch) {
        return actionRepository.selectRoleActions(actionsSearch);
    }

    @Transactional(readOnly = true)
    public Action getAction(ActionSearch actionSearch) {
        Optional<Action> foundAction = actionRepository.selectAction(actionSearch);

        return foundAction.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ACTION));
    }

    @Transactional
    public Action saveAction(ActionSave actionSave) {
        ActionSearch actionSearch = ActionSearch.ofActionCode(actionSave.getActionCode());
        Optional<Action> existingAction = actionRepository.selectAction(actionSearch);
        if (existingAction.isPresent()) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Authority.Label.ACTION_CODE,
                    actionSave.getActionCode());
        }

        int createdCount = actionRepository.insertAction(actionSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        Optional<Action> foundAction = actionRepository.selectAction(actionSearch);

        return foundAction.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public void updateAction(ActionUpdate actionUpdate) {
        ActionSearch actionSearch = ActionSearch.ofActionCode(actionUpdate.getActionCode());
        Action action = getAction(actionSearch);
        if (action.isDeleting(actionUpdate.getIsEnabled())) {
            validateDeletable(action.getActionCode());
        }

        int updatedCount = actionRepository.updateAction(actionUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }
    }

    @Transactional
    public void deleteAction(ActionDelete actionDelete) {
        ActionSearch actionSearch = ActionSearch.ofActionCode(actionDelete.getActionCode());
        Action action = getAction(actionSearch);
        action.delete();
        validateDeletable(action.getActionCode());

        ActionUpdate actionUpdate = ActionUpdate.ofDelete(actionDelete);
        int deletedCount = actionRepository.updateAction(actionUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    @Transactional
    public void operateActions(ActionOperation actionOperation) {
        if (actionOperation.hasDeleteTargets()) {
            actionOperation.getActionDeletes().forEach(this::deleteAction);
        }

        if (actionOperation.hasUpdateTargets()) {
            actionOperation.getActionUpdates().forEach(this::updateAction);
        }

        if (actionOperation.hasSaveTargets()) {
            actionOperation.getActionSaves().forEach(this::saveAction);
        }
    }

    private void validateDeletable(String actionCode) {
        MenusSearch menusSearch = MenusSearch.ofEnabledActionCode(actionCode);
        Page<Menu> enabledMenus = menuService.getMenus(menusSearch);
        if (!enabledMenus.isEmpty()) {
            throw new RestException(TranslationKey.Authority.Message.ACTION_DELETE_FAILURE_BY_MENUS);
        }
    }
}
