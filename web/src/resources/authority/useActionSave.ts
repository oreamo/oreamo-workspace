import { Action, ActionSave } from "@/models/authority-model";
import { useAction } from "@/resources/_hooks/useAction";

export function useActionSave() {
  return useAction<ActionSave, Action>({
    url: "/actions",
  });
}
