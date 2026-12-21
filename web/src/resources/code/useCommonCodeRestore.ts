import { CommonCodeRestore } from "@/models/code-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseCommonCodeRestoreOptions {
  commonCode?: string;
}

export function useCommonCodeRestore({
  commonCode,
}: UseCommonCodeRestoreOptions) {
  return useAction<CommonCodeRestore, boolean>({
    url: `/common-codes/${commonCode}/restore`,
    method: "put",
    invalidateUrls: ["/common-codes"],
  });
}
