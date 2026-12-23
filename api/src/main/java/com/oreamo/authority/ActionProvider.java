package com.oreamo.authority;

import java.util.List;
import java.util.Optional;

import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActionProvider {

    private final ActionRepository actionRepository;

    @Transactional(readOnly = true)
    public Optional<Action> findAction(ActionSearch actionSearch) {
        return actionRepository.selectAction(actionSearch);
    }

    @Transactional(readOnly = true)
    public List<RoleAction> getRoleActions(ActionsSearch actionsSearch) {
        return actionRepository.selectRoleActions(actionsSearch);
    }
}
