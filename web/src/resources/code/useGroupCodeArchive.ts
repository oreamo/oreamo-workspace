import { GroupCodeArchive } from "@/models/code-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseGroupCodeArchiveOptions {
  groupCode?: string;
}

export function useGroupCodeArchive({ groupCode }: UseGroupCodeArchiveOptions) {
  return useAction<GroupCodeArchive, boolean>({
    url: `/group-codes/${groupCode}/archive`,
    method: "put",
    invalidateUrls: ["/group-codes"],
  });
}
