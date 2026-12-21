import { RoleAction } from "@/models/authority-model";
import { DataRecord } from "@/models/common-model";

export interface LoginInfo {
  username: string;
  password: string;
}

export interface LoginResult {
  passwordChangeRequired: boolean;
}

export interface UserPasswordChange {
  username: string;
  currentPassword: string;
  newPassword: string;
}

export interface UserSessionPasswordChange {
  currentPassword: string;
  newPassword: string;
}

export interface UserInfo {
  username: string;
  name: string;
  email: string;
  roleCode: string;
  roleActions: RoleAction[];
  profileImageFileGroupId?: string;
  profileImageFileId?: string;
}

export interface UserSessionUpdate {
  name: string;
  email: string;
}

export interface UserProfileImageUpdate {
  fileGroupId: string;
}

export interface User extends DataRecord {
  username: string;
  name: string;
  email: string;
  password?: string;
  roleCode: string;
}

export interface UserSearch {
  username?: string;
  roleCode?: string;
  dataStatus?: string;
}

export interface UserSave {
  username: string;
  name: string;
  email: string;
  password?: string;
  roleCode: string;
}

export interface UserUpdate {
  username: string;
  name: string;
  email: string;
  roleCode: string;
}

export interface UserPasswordReset {
  username: string;
}

export interface UserDelete {
  username: string;
}

export interface UserArchive {
  username: string;
}

export interface UserRestore {
  username: string;
}

export interface UserOperate {
  userSaves?: UserSave[];
  userUpdates?: UserUpdate[];
  userArchives?: UserArchive[];
}
