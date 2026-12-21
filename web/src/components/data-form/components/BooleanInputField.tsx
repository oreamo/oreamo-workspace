import { FieldPath, FieldValues } from "react-hook-form";

import {
  BooleanInput,
  BooleanInputProps,
} from "@/components/common/input/BooleanInput";
import { Field, FieldProps } from "@/components/data-form/_components/Field";

export interface BooleanInputFieldProps<
  TFieldValues extends FieldValues,
  TName extends FieldPath<TFieldValues>,
> extends FieldProps<
  TFieldValues,
  TName,
  Omit<
    BooleanInputProps,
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
  return (
    <Field
      {...fieldProps}
      render={({ field, error }) => (
        <BooleanInput
          {...renderProps}
          ref={field.ref}
          label={label}
          value={field.value}
          placeholder={placeholder}
          disabled={disabled}
          readonly={readonly}
          error={error}
          onChange={field.onChange}
          onBlur={field.onBlur}
        />
      )}
    />
  );
}
