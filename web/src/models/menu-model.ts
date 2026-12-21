import { DataRecord } from "@/models/common-model";

export interface Menu extends DataRecord {
  menuId: string;
  menuName: string;
  menuType: string;
  url: string;
  parentMenuId?: string;
  sortOrder: number;
  iconName?: string;
  actionCode?: string;
}

export interface MenuTreeNode {
  menuId: string;
  menuName: string;
  menuType: string;
  parentMenuId?: string;
  url?: string;
  sortOrder: number;
  iconName?: string;
  subMenus?: MenuTreeNode[];
}

export interface MenuSearch {
  menuName?: string;
  dataStatus?: string;
}

export interface MenuSave {
  menuId: string;
  menuName: string;
  menuType: string;
  url: string;
  parentMenuId?: string;
  sortOrder: number;
  iconName?: string;
  actionCode?: string;
}

export interface MenuUpdate {
  menuId: string;
  menuName: string;
  iconName?: string;
  actionCode?: string;
}

export interface MenuDelete {
  menuId: string;
}

export interface MenuArchive {
  menuId: string;
}

export interface MenuRestore {
  menuId: string;
}

export interface MenuOperate {
  menuSaves?: MenuSave[];
  menuUpdates?: MenuUpdate[];
  menuArchives?: MenuArchive[];
}
