import { DataRecord } from "@/models/common-model";

export interface Role extends DataRecord {
  roleCode: string;
  roleName: string;
  sortOrder: number;
}

export interface RoleAction {
  actionCode: string;
}

export interface RoleSearch {
  roleName?: string;
  actionCodes?: string[];
  isEnabled?: boolean;
}

export interface RoleInfo {
  roleCode: string;
  roleName: string;
}

export interface RoleSave {
  roleCode: string;
  roleName: string;
  sortOrder: number;
}

export interface RoleUpdate {
  roleCode: string;
  roleName: string;
  sortOrder: number;
  isEnabled: boolean;
}

export interface RoleDelete {
  roleCode: string;
}

export interface RoleOperate {
  roleSaves?: RoleSave[];
  roleUpdates?: RoleUpdate[];
  roleDeletes?: RoleDelete[];
}

export interface Action extends DataRecord {
  actionCode: string;
  actionName: string;
  actionType: string;
  actionDescription?: string;
  sortOrder: number;
}

export interface ActionInfo {
  actionCode: string;
  actionName: string;
  actionType: string;
}

export interface ActionSearch {
  roleCode?: string;
  isEnabled?: boolean;
}

export interface ActionSave {
  actionCode: string;
  actionName: string;
  actionType: string;
  actionDescription?: string;
  sortOrder: number;
}

export interface ActionUpdate {
  actionCode: string;
  actionName: string;
  actionDescription?: string;
  sortOrder: number;
  isEnabled: boolean;
}

export interface ActionDelete {
  actionCode: string;
}

export interface ActionOperate {
  actionSaves?: ActionSave[];
  actionUpdates?: ActionUpdate[];
  actionDeletes?: ActionDelete[];
}
