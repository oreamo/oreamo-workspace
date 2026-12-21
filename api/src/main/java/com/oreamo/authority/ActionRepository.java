package com.oreamo.authority;

import java.util.List;
import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionArchive;
import com.oreamo.authority.model.ActionDelete;
import com.oreamo.authority.model.ActionRestore;
import com.oreamo.authority.model.ActionSave;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.authority.model.ActionUpdate;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ActionRepository {

    Page<Action> selectActions(ActionsSearch actionsSearch);

    List<RoleAction> selectRoleActions(ActionsSearch actionsSearch);

    Optional<Action> selectAction(ActionSearch actionSearch);

    boolean existsAction(String actionCode);

    int insertAction(ActionSave actionSave);

    int updateAction(ActionUpdate actionUpdate);

    int archiveAction(ActionArchive actionArchive);

    int restoreAction(ActionRestore actionRestore);

    int deleteAction(ActionDelete actionDelete);
}
