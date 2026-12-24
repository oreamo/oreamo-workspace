import { DataRecord } from "@/models/common-model";

export interface LLMConfig extends DataRecord {
  llmKey: string;
  llmType: string;
  llmProvider: string;
  llmModel: string;
  isDefault: boolean;
  isArchived: boolean;
}

export interface LLMConfigUpdate {
  llmKey: string;
  llmProvider: string;
  llmModel: string;
  llmApiKey: string;
}

export interface LLMConfigSave {
  llmKey: string;
  llmType: string;
  llmProvider: string;
  llmModel: string;
  llmApiKey: string;
}
