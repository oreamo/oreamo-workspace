import { TranslationRestore } from "@/models/translation-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseTranslationRestoreOptions {
  translationCode?: string;
}

export function useTranslationRestore({
  translationCode,
}: UseTranslationRestoreOptions) {
  return useAction<TranslationRestore, boolean>({
    url: `/translations/${translationCode}/restore`,
    method: "put",
    invalidateUrls: ["/translations"],
  });
}
