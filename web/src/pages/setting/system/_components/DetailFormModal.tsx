import { ReactNode } from "react";

import { FieldValues } from "react-hook-form";

import { Modal } from "@/components/common/overlay/Modal";
import { DetailForm } from "@/components/data-form/components/DetailForm";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";
import { useSystemConfirm } from "@/stores/system-dialog-store";
import { useSystemToast } from "@/stores/system-toast-store";

interface MutateOptions {
  onSuccess: () => void;
}

interface DetailFormModalProps<TFieldValues extends FieldValues> {
  open: boolean;
  keyValue?: string;
  labelKey: string;
  formValue?: TFieldValues;
  isEditMode: boolean;
  readonly?: boolean;
  getTargetValue: (data: TFieldValues) => string;
  onSubmit: (data: TFieldValues, options: MutateOptions) => void;
  archiveWarning?: string;
  deleteWarning?: string;
  onArchive?: (options: MutateOptions) => void;
  onRestore?: (options: MutateOptions) => void;
  onDelete?: (options: MutateOptions) => void;
  onClose: () => void;
  children: ReactNode;
}

export function DetailFormModal<TFieldValues extends FieldValues>({
  open,
  keyValue,
  labelKey,
  formValue,
  isEditMode,
  readonly = false,
  getTargetValue,
  onSubmit,
  archiveWarning,
  deleteWarning,
  onArchive,
  onRestore,
  onDelete,
  onClose,
  children,
}: DetailFormModalProps<TFieldValues>) {
  const { translate } = useTranslate();
  const confirm = useSystemConfirm();
  const toast = useSystemToast();

  const { form, handleSubmit, handleEnter } = useDataForm<TFieldValues>({
    values: formValue,
    onValid: (data) => {
      const targetValue = getTargetValue(data);

      const confirmMessage = isEditMode
        ? translate(TRANSLATION_KEY.common.message.UPDATE_CONFIRM, {
            updateTarget: labelKey,
            updateTargetValue: targetValue,
          })
        : translate(TRANSLATION_KEY.common.message.CREATE_CONFIRM, {
            createTarget: labelKey,
            createTargetValue: targetValue,
          });

      const successMessage = isEditMode
        ? translate(TRANSLATION_KEY.common.message.UPDATE_SUCCESS, {
            updateTarget: labelKey,
            updateTargetValue: targetValue,
          })
        : translate(TRANSLATION_KEY.common.message.CREATE_SUCCESS, {
            createTarget: labelKey,
            createTargetValue: targetValue,
          });

      confirm({
        content: confirmMessage,
        onConfirm: () => {
          onSubmit(data, {
            onSuccess: () => {
              toast({ type: "success", message: successMessage });
              onClose();
            },
          });
        },
      });
    },
  });

  const dataStatus = (formValue as { dataStatus?: string } | undefined)
    ?.dataStatus;
  const isEnabled = dataStatus === "ENABLED";
  const isArchived = dataStatus === "ARCHIVED";

  const joinWarning = (content: string, warning?: string) => {
    return warning ? `${content}\n${warning}` : content;
  };

  const handleStatusChange = ({
    mutate,
    confirmKey,
    successKey,
    targetKey,
    targetValueKey,
    warning,
  }: {
    mutate?: (options: MutateOptions) => void;
    confirmKey: string;
    successKey: string;
    targetKey: string;
    targetValueKey: string;
    warning?: string;
  }) => {
    if (!mutate || !keyValue) return;

    confirm({
      content: joinWarning(
        translate(confirmKey, {
          [targetKey]: labelKey,
          [targetValueKey]: keyValue,
        }),
        warning,
      ),
      onConfirm: () => {
        mutate({
          onSuccess: () => {
            toast({
              type: "success",
              message: translate(successKey, {
                [targetKey]: labelKey,
                [targetValueKey]: keyValue,
              }),
            });
            onClose();
          },
        });
      },
    });
  };

  const handleArchive = () => {
    handleStatusChange({
      mutate: onArchive,
      confirmKey: TRANSLATION_KEY.common.message.ARCHIVE_CONFIRM,
      successKey: TRANSLATION_KEY.common.message.ARCHIVE_SUCCESS,
      targetKey: "archiveTarget",
      targetValueKey: "archiveTargetValue",
      warning: archiveWarning,
    });
  };

  const handleRestore = () => {
    handleStatusChange({
      mutate: onRestore,
      confirmKey: TRANSLATION_KEY.common.message.RESTORE_CONFIRM,
      successKey: TRANSLATION_KEY.common.message.RESTORE_SUCCESS,
      targetKey: "restoreTarget",
      targetValueKey: "restoreTargetValue",
    });
  };

  const handleDelete = () => {
    handleStatusChange({
      mutate: onDelete,
      confirmKey: TRANSLATION_KEY.common.message.DELETE_CONFIRM,
      successKey: TRANSLATION_KEY.common.message.DELETE_SUCCESS,
      targetKey: "deleteTarget",
      targetValueKey: "deleteTargetValue",
      warning: deleteWarning,
    });
  };

  return (
    <Modal
      open={open}
      title={translate(labelKey)}
      actions={[
        {
          status: "default",
          label: !readonly
            ? translate(TRANSLATION_KEY.common.label.CANCEL)
            : translate(TRANSLATION_KEY.common.label.CLOSE),
          onClick: onClose,
        },
        ...(isEditMode && isEnabled && onArchive
          ? [
              {
                status: "caution" as const,
                label: translate(TRANSLATION_KEY.common.label.ARCHIVE),
                onClick: handleArchive,
              },
            ]
          : []),
        ...(isEditMode && isArchived && onDelete
          ? [
              {
                status: "caution" as const,
                label: translate(TRANSLATION_KEY.common.label.DELETE),
                onClick: handleDelete,
              },
            ]
          : []),
        ...(isEditMode && isArchived && onRestore
          ? [
              {
                status: "submit" as const,
                label: translate(TRANSLATION_KEY.common.label.RESTORE),
                onClick: handleRestore,
              },
            ]
          : []),
        ...(!readonly && !isArchived
          ? [
              {
                status: "submit" as const,
                label: isEditMode
                  ? translate(TRANSLATION_KEY.common.label.EDIT)
                  : translate(TRANSLATION_KEY.common.label.SAVE),
                onClick: handleSubmit,
              },
            ]
          : []),
      ]}
      onClose={onClose}
    >
      <DetailForm form={form} onEnter={handleEnter}>
        {children}
      </DetailForm>
    </Modal>
  );
}
