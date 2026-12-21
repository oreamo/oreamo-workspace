package com.oreamo.menu;

import java.util.List;
import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.menu.model.Menu;
import com.oreamo.menu.model.MenuSave;
import com.oreamo.menu.model.MenuSearch;
import com.oreamo.menu.model.MenuTreeNode;
import com.oreamo.menu.model.MenuUpdate;
import com.oreamo.menu.model.MenusSearch;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MenuRepository {

    Page<Menu> selectMenus(MenusSearch menusSearch);

    Optional<Menu> selectMenu(MenuSearch menuSearch);

    boolean existsMenu(String menuId);

    List<MenuTreeNode> selectMenuTreeNodes(List<String> actionCodes);

    int insertMenu(MenuSave menuSave);

    boolean existsEnabledMenuByActionCode(String actionCode);

    int updateMenu(MenuUpdate menuUpdate);
}
