import { UserRestore } from "@/models/user-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseUserRestoreOptions {
  username?: string;
}

export function useUserRestore({ username }: UseUserRestoreOptions) {
  return useAction<UserRestore, boolean>({
    url: `/users/${username}/restore`,
    method: "put",
    invalidateUrls: ["/users"],
  });
}
