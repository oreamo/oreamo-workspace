import { Ref } from "react";

import { SelectInput } from "@/components/common/input/SelectInput";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";

const BOOLEAN_TRUE = "Y";

const BOOLEAN_FALSE = "N";

export interface BooleanInputProps {
  ref?: Ref<HTMLInputElement>;
  label?: string;
  placeholder?: string;
  disabled?: boolean;
  readonly?: boolean;
  error?: string;
  value?: boolean | null;
  onChange?: (value: boolean | undefined) => void;
  onBlur?: () => void;
}

export function BooleanInput({
  ref,
  label,
  placeholder,
  disabled = false,
  readonly = false,
  error,
  value,
  onChange,
  onBlur,
}: BooleanInputProps) {
  const { translate } = useTranslate();

  const options = [
    { value: BOOLEAN_TRUE, label: translate(TRANSLATION_KEY.common.label.YES) },
    { value: BOOLEAN_FALSE, label: translate(TRANSLATION_KEY.common.label.NO) },
  ];

  const selectValue = (() => {
    if (value === undefined || value === null) {
      return "";
    }
    return value ? BOOLEAN_TRUE : BOOLEAN_FALSE;
  })();

  const handleChange = (selected: string | number | null) => {
    if (selected === null || selected === "") {
      onChange?.(undefined);
      return;
    }
    onChange?.(selected === BOOLEAN_TRUE);
  };

  return (
    <SelectInput
      ref={ref}
      label={label}
      value={selectValue}
      placeholder={placeholder}
      disabled={disabled}
      readonly={readonly}
      options={options}
      error={error}
      onChange={handleChange}
      onBlur={onBlur}
    />
  );
}
