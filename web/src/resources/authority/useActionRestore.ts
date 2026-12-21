import { ActionRestore } from "@/models/authority-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseActionRestoreOptions {
  actionCode?: string;
}

export function useActionRestore({ actionCode }: UseActionRestoreOptions) {
  return useAction<ActionRestore, boolean>({
    url: `/actions/${actionCode}/restore`,
    method: "put",
    invalidateUrls: ["/actions", "/roles"],
  });
}
