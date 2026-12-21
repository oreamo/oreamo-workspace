import { MenuRestore } from "@/models/menu-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseMenuRestoreOptions {
  menuId?: string;
}

export function useMenuRestore({ menuId }: UseMenuRestoreOptions) {
  return useAction<MenuRestore, boolean>({
    url: `/menus/${menuId}/restore`,
    method: "put",
    invalidateUrls: ["/menus"],
  });
}
