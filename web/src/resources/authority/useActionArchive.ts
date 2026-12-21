import { ActionArchive } from "@/models/authority-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseActionArchiveOptions {
  actionCode?: string;
}

export function useActionArchive({ actionCode }: UseActionArchiveOptions) {
  return useAction<ActionArchive, boolean>({
    url: `/actions/${actionCode}/archive`,
    method: "put",
    invalidateUrls: ["/actions", "/roles"],
  });
}
