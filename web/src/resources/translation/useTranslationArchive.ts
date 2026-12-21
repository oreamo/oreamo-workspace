import { TranslationArchive } from "@/models/translation-model";
import { useAction } from "@/resources/_hooks/useAction";

interface UseTranslationArchiveOptions {
  translationCode?: string;
}

export function useTranslationArchive({
  translationCode,
}: UseTranslationArchiveOptions) {
  return useAction<TranslationArchive, boolean>({
    url: `/translations/${translationCode}/archive`,
    method: "put",
    invalidateUrls: ["/translations"],
  });
}
