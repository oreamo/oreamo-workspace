import { DetailForm } from "@/components/data-form/components/DetailForm";
import { NumberInputField } from "@/components/data-form/components/NumberInputField";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextareaField } from "@/components/data-form/components/TextareaField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Action } from "@/models/authority-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useAction } from "@/resources/authority/useAction";
import { useActionArchive } from "@/resources/authority/useActionArchive";
import { useActionDelete } from "@/resources/authority/useActionDelete";
import { useActionRestore } from "@/resources/authority/useActionRestore";
import { useActionSave } from "@/resources/authority/useActionSave";
import { useActionUpdate } from "@/resources/authority/useActionUpdate";

interface ActionDialogProps {
  open: boolean;
  actionValue?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function ActionDialog({
  open,
  actionValue,
  readonly = false,
  onClose,
}: ActionDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions([
    "DATA_STATUS",
    "ACTION_TYPE",
  ]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();

  const { data: action, isEnabled: isEditMode } = useAction({
    actionCode: actionValue,
  });

  const isArchived = action?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_ACTION_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_ACTION_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_ACTION_DELETE]);

  const { mutate: saveAction } = useActionSave();
  const { mutate: updateAction } = useActionUpdate({
    actionCode: actionValue,
  });
  const { mutate: archiveAction } = useActionArchive({
    actionCode: actionValue,
  });
  const { mutate: restoreAction } = useActionRestore({
    actionCode: actionValue,
  });
  const { mutate: deleteAction } = useActionDelete({
    actionCode: actionValue,
  });

  const handleSubmit = (data: Action, options: { onSuccess: () => void }) => {
    if (isEditMode) {
      updateAction(
        {
          actionCode: data.actionCode,
          actionName: data.actionName,
          actionDescription: data.actionDescription,
          sortOrder: data.sortOrder,
        },
        options,
      );
      return;
    }

    saveAction(
      {
        actionCode: data.actionCode,
        actionName: data.actionName,
        actionType: data.actionType,
        actionDescription: data.actionDescription,
        sortOrder: data.sortOrder,
      },
      options,
    );
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveAction({ actionCode: actionValue as string }, options);
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreAction({ actionCode: actionValue as string }, options);
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteAction({ actionCode: actionValue as string }, options);
  };

  return (
    <DetailFormModal<Action>
      open={open}
      keyValue={actionValue}
      labelKey={TRANSLATION_KEY.authority.label.ACTION}
      formValue={action}
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.actionCode}
      onSubmit={handleSubmit}
      archiveWarning={translate(
        TRANSLATION_KEY.authority.message.ACTION_ARCHIVE_WARNING,
      )}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ACTION_CODE)}
        required
      >
        <TextInputField<Action, "actionCode">
          name="actionCode"
          label={translate(TRANSLATION_KEY.authority.label.ACTION_CODE)}
          required
          readonly={isEditMode || formReadonly}
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ACTION_NAME)}
        required
      >
        <TextInputField<Action, "actionName">
          name="actionName"
          label={translate(TRANSLATION_KEY.authority.label.ACTION_NAME)}
          required
          readonly={formReadonly}
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ACTION_TYPE)}
        required
      >
        <SelectInputField<Action, "actionType">
          name="actionType"
          label={translate(TRANSLATION_KEY.authority.label.ACTION_TYPE)}
          required
          readonly={isEditMode || formReadonly}
          options={getOptions("ACTION_TYPE")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
      >
        <TextareaField<Action, "actionDescription">
          name="actionDescription"
          label={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
          readonly={formReadonly}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
        required
      >
        <NumberInputField<Action, "sortOrder">
          name="sortOrder"
          label={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
          required
          readonly={formReadonly}
          renderProps={{
            min: 1,
          }}
        />
      </DetailForm.Item>
      {isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
        >
          <SelectInputField<Action, "dataStatus">
            name="dataStatus"
            label={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
            readonly
            options={getOptions("DATA_STATUS")}
          />
        </DetailForm.Item>
      )}
    </DetailFormModal>
  );
}
