package com.oreamo.menu;

import java.util.List;

import com.oreamo.menu.model.Menu;
import com.oreamo.menu.model.MenusSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuExternalService {

    private final MenuRepository menuRepository;

    @Transactional(readOnly = true)
    public List<Menu> getMenus(MenusSearch menusSearch) {
        return menuRepository.selectMenus(menusSearch);
    }
}
