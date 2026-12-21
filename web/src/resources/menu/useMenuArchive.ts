import { MenuArchive } from "@/models/menu-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseMenuArchiveOptions {
  menuId?: string;
}

export function useMenuArchive({ menuId }: UseMenuArchiveOptions) {
  return useAction<MenuArchive, boolean>({
    url: `/menus/${menuId}/archive`,
    method: "put",
    invalidateUrls: ["/menus"],
  });
}
