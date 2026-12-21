import { GroupCodeRestore } from "@/models/code-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseGroupCodeRestoreOptions {
  groupCode?: string;
}

export function useGroupCodeRestore({ groupCode }: UseGroupCodeRestoreOptions) {
  return useAction<GroupCodeRestore, boolean>({
    url: `/group-codes/${groupCode}/restore`,
    method: "put",
    invalidateUrls: ["/group-codes"],
  });
}
