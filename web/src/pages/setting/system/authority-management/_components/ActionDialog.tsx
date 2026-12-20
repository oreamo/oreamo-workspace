import { DetailForm } from "@/components/data-form/components/DetailForm";
import { NumberInputField } from "@/components/data-form/components/NumberInputField";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextareaField } from "@/components/data-form/components/TextareaField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useActiveOptions } from "@/hooks/useActiveOptions";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Action } from "@/models/authority-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useAction } from "@/resources/authority/useAction";
import { useActionDelete } from "@/resources/authority/useActionDelete";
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
  const { getCodeOptions: getOptions } = useCodeOptions(["ACTION_TYPE"]);
  const { activeOptions } = useActiveOptions();
  const { translate } = useTranslate();

  const { data: action, isEnabled: isEditMode } = useAction({
    actionCode: actionValue,
  });

  const { mutate: saveAction } = useActionSave();
  const { mutate: updateAction } = useActionUpdate({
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
          isActive: data.isActive,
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
        isActive: data.isActive,
      },
      options,
    );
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
      readonly={readonly}
      getTargetValue={(data) => data.actionCode}
      onSubmit={handleSubmit}
      onDelete={handleDelete}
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
          readonly={isEditMode || readonly}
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
          readonly={readonly}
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
          readonly={isEditMode || readonly}
          options={getOptions("ACTION_TYPE")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
      >
        <TextareaField<Action, "actionDescription">
          name="actionDescription"
          label={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
          readonly={readonly}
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
          readonly={readonly}
          renderProps={{
            min: 1,
          }}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.IS_ACTIVE)}
        required
      >
        <SelectInputField<Action, "isActive">
          name="isActive"
          label={translate(TRANSLATION_KEY.common.label.IS_ACTIVE)}
          required
          readonly={readonly}
          options={activeOptions}
        />
      </DetailForm.Item>
    </DetailFormModal>
  );
}
