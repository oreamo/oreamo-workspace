import { RoleRestore } from "@/models/authority-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseRoleRestoreOptions {
  roleCode?: string;
}

export function useRoleRestore({ roleCode }: UseRoleRestoreOptions) {
  return useAction<RoleRestore, boolean>({
    url: `/roles/${roleCode}/restore`,
    method: "put",
    invalidateUrls: ["/roles", "/actions"],
  });
}
