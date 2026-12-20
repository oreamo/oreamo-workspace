import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";

export function useActiveOptions() {
  const { translate } = useTranslate();

  const activeOptions = [
    { value: true, label: translate(TRANSLATION_KEY.common.label.ACTIVE) },
    { value: false, label: translate(TRANSLATION_KEY.common.label.INACTIVE) },
  ];

  const getActiveName = (isActive?: boolean) => {
    return (
      activeOptions.find((option) => option.value === isActive)?.label ?? ""
    );
  };

  return {
    activeOptions,
    getActiveName,
  };
}
