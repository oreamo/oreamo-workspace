package com.oreamo.authority;

import java.util.List;
import java.util.Optional;

import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActionExternalService {

    private final ActionRepository actionRepository;

    @Transactional(readOnly = true)
    public Action getAction(ActionSearch actionSearch) {
        Optional<Action> foundAction = actionRepository.selectAction(actionSearch);

        return foundAction.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ACTION));
    }

    @Transactional(readOnly = true)
    public List<RoleAction> getRoleActions(ActionsSearch actionsSearch) {
        return actionRepository.selectRoleActions(actionsSearch);
    }
}
