import { RoleArchive } from "@/models/authority-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseRoleArchiveOptions {
  roleCode?: string;
}

export function useRoleArchive({ roleCode }: UseRoleArchiveOptions) {
  return useAction<RoleArchive, boolean>({
    url: `/roles/${roleCode}/archive`,
    method: "put",
    invalidateUrls: ["/roles", "/actions"],
  });
}
