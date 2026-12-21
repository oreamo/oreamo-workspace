import { CommonCodeArchive } from "@/models/code-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseCommonCodeArchiveOptions {
  commonCode?: string;
}

export function useCommonCodeArchive({
  commonCode,
}: UseCommonCodeArchiveOptions) {
  return useAction<CommonCodeArchive, boolean>({
    url: `/common-codes/${commonCode}/archive`,
    method: "put",
    invalidateUrls: ["/common-codes"],
  });
}
