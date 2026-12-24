import { useAction } from "@/resources/_hooks/useAction";

interface UseLLMConfigTestOptions {
  llmKey?: string;
}

export function useLLMConfigTest({ llmKey }: UseLLMConfigTestOptions) {
  return useAction<void, boolean>({
    url: `/llm-configs/${llmKey}/test`,
  });
}
