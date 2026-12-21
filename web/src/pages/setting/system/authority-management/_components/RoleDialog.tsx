import { DetailForm } from "@/components/data-form/components/DetailForm";
import { NumberInputField } from "@/components/data-form/components/NumberInputField";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Role } from "@/models/authority-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useRole } from "@/resources/authority/useRole";
import { useRoleArchive } from "@/resources/authority/useRoleArchive";
import { useRoleDelete } from "@/resources/authority/useRoleDelete";
import { useRoleRestore } from "@/resources/authority/useRoleRestore";
import { useRoleSave } from "@/resources/authority/useRoleSave";
import { useRoleUpdate } from "@/resources/authority/useRoleUpdate";

interface RoleDialogProps {
  open: boolean;
  roleValue?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function RoleDialog({
  open,
  roleValue,
  readonly = false,
  onClose,
}: RoleDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions(["DATA_STATUS"]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();

  const { data: role, isEnabled: isEditMode } = useRole({
    roleCode: roleValue,
  });

  const isArchived = role?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_ROLE_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_ROLE_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_ROLE_DELETE]);

  const { mutate: saveRole } = useRoleSave();
  const { mutate: updateRole } = useRoleUpdate({ roleCode: roleValue });
  const { mutate: archiveRole } = useRoleArchive({ roleCode: roleValue });
  const { mutate: restoreRole } = useRoleRestore({ roleCode: roleValue });
  const { mutate: deleteRole } = useRoleDelete({ roleCode: roleValue });

  const handleSubmit = (data: Role, options: { onSuccess: () => void }) => {
    if (isEditMode) {
      updateRole(
        {
          roleCode: data.roleCode,
          roleName: data.roleName,
          sortOrder: data.sortOrder,
        },
        options,
      );
      return;
    }

    saveRole(
      {
        roleCode: data.roleCode,
        roleName: data.roleName,
        sortOrder: data.sortOrder,
      },
      options,
    );
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveRole({ roleCode: roleValue as string }, options);
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreRole({ roleCode: roleValue as string }, options);
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteRole({ roleCode: roleValue as string }, options);
  };

  return (
    <DetailFormModal<Role>
      open={open}
      keyValue={roleValue}
      labelKey={TRANSLATION_KEY.authority.label.ROLE}
      formValue={role}
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.roleCode}
      onSubmit={handleSubmit}
      archiveWarning={translate(
        TRANSLATION_KEY.authority.message.ROLE_ARCHIVE_WARNING,
      )}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ROLE_CODE)}
        required
      >
        <TextInputField<Role, "roleCode">
          name="roleCode"
          label={translate(TRANSLATION_KEY.authority.label.ROLE_CODE)}
          required
          readonly={isEditMode || formReadonly}
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ROLE_NAME)}
        required
      >
        <TextInputField<Role, "roleName">
          name="roleName"
          label={translate(TRANSLATION_KEY.authority.label.ROLE_NAME)}
          required
          readonly={formReadonly}
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
        required
      >
        <NumberInputField<Role, "sortOrder">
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
          <SelectInputField<Role, "dataStatus">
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
