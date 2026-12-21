import { FieldPath, FieldValues } from "react-hook-form";

import {
  SelectInput,
  SelectInputProps,
} from "@/components/common/input/SelectInput";
import { Field, FieldProps } from "@/components/data-form/_components/Field";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";

const BOOLEAN_TRUE = "Y";

const BOOLEAN_FALSE = "N";

export interface BooleanInputFieldProps<
  TFieldValues extends FieldValues,
  TName extends FieldPath<TFieldValues>,
> extends FieldProps<
  TFieldValues,
  TName,
  Omit<
    SelectInputProps,
    | "options"
    | "error"
    | "value"
    | "onChange"
    | "label"
    | "placeholder"
    | "disabled"
    | "readonly"
  >
> {}

export function BooleanInputField<
  TFieldValues extends FieldValues,
  TName extends FieldPath<TFieldValues>,
>({
  label,
  placeholder,
  disabled = false,
  readonly = false,
  renderProps,
  ...fieldProps
}: BooleanInputFieldProps<TFieldValues, TName>) {
  const { translate } = useTranslate();

  const options = [
    { value: BOOLEAN_TRUE, label: translate(TRANSLATION_KEY.common.label.YES) },
    { value: BOOLEAN_FALSE, label: translate(TRANSLATION_KEY.common.label.NO) },
  ];

  const toSelectValue = (value: boolean | undefined | null) => {
    if (value === undefined || value === null) return "";
    return value ? BOOLEAN_TRUE : BOOLEAN_FALSE;
  };

  return (
    <Field
      {...fieldProps}
      render={({ field, error }) => {
        const handleChange = (value: string | number | null) => {
          if (value === null || value === "") {
            field.onChange(undefined);
            return;
          }
          field.onChange(value === BOOLEAN_TRUE);
        };

        return (
          <SelectInput
            {...renderProps}
            ref={field.ref}
            label={label}
            value={toSelectValue(field.value)}
            placeholder={placeholder}
            disabled={disabled}
            readonly={readonly}
            options={options}
            error={error}
            onChange={handleChange}
            onBlur={field.onBlur}
          />
        );
      }}
    />
  );
}
