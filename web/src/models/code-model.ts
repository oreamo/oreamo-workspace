import { DataRecord } from "@/models/common-model";

export interface GroupCode extends DataRecord {
  groupCode: string;
  groupCodeName: string;
  groupCodeDescription?: string;
  sortOrder: number;
  commonCodes: CommonCode[];
}

export interface GroupCodeSearch {
  groupCodeName?: string;
  commonCodeName?: string;
  dataStatus?: string;
}

export interface GroupCodeSave {
  groupCode: string;
  groupCodeName: string;
  groupCodeDescription?: string;
  sortOrder: number;
}

export interface GroupCodeUpdate {
  groupCode: string;
  groupCodeName: string;
  groupCodeDescription?: string;
}

export interface GroupCodeDelete {
  groupCode: string;
}

export interface GroupCodeArchive {
  groupCode: string;
}

export interface GroupCodeRestore {
  groupCode: string;
}

export interface GroupCodeOperate {
  groupCodeSaves?: GroupCodeSave[];
  groupCodeUpdates?: GroupCodeUpdate[];
  groupCodeArchives?: GroupCodeArchive[];
}

export interface CommonCode extends DataRecord {
  groupCode: string;
  commonCode: string;
  commonCodeName: string;
  commonCodeDescription: string;
  sortOrder: number;
}

export interface CommonCodeInfo {
  groupCode: string;
  commonCode: string;
  commonCodeName: string;
}

export interface CommonCodeSearch {
  groupCode?: string;
}

export interface CommonCodeSave {
  groupCode: string;
  commonCode: string;
  commonCodeName: string;
  commonCodeDescription?: string;
  sortOrder: number;
}

export interface CommonCodeUpdate {
  groupCode: string;
  commonCode: string;
  commonCodeName: string;
  commonCodeDescription?: string;
}

export interface CommonCodeDelete {
  groupCode: string;
  commonCode: string;
}

export interface CommonCodeArchive {
  groupCode: string;
  commonCode: string;
}

export interface CommonCodeRestore {
  groupCode: string;
  commonCode: string;
}

export interface CommonCodeOperate {
  commonCodeSaves?: CommonCodeSave[];
  commonCodeUpdates?: CommonCodeUpdate[];
  commonCodeArchives?: CommonCodeArchive[];
}
