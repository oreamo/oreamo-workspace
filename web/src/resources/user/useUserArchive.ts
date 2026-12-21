import { UserArchive } from "@/models/user-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseUserArchiveOptions {
  username?: string;
}

export function useUserArchive({ username }: UseUserArchiveOptions) {
  return useAction<UserArchive, boolean>({
    url: `/users/${username}/archive`,
    method: "put",
    invalidateUrls: ["/users"],
  });
}
