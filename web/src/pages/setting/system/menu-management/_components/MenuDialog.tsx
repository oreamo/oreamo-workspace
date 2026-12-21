import { useIcon } from "@/components/common/display/hooks/useIcon";
import { Flex } from "@/components/common/layout/Flex";
import { DetailForm } from "@/components/data-form/components/DetailForm";
import { NumberInputField } from "@/components/data-form/components/NumberInputField";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { ACTION } from "@/constants/action-constant";
import { ACTION_TYPE } from "@/constants/code-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Menu } from "@/models/menu-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { MenuIconGuideButton } from "@/pages/setting/system/menu-management/_components/MenuIconGuideButton";
import { useActionInfos } from "@/resources/authority/useActionInfos";
import { useMenu } from "@/resources/menu/useMenu";
import { useMenuArchive } from "@/resources/menu/useMenuArchive";
import { useMenuDelete } from "@/resources/menu/useMenuDelete";
import { useMenuRestore } from "@/resources/menu/useMenuRestore";
import { useMenuSave } from "@/resources/menu/useMenuSave";
import { useMenuUpdate } from "@/resources/menu/useMenuUpdate";

interface MenuDialogProps {
  open: boolean;
  menuValue?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function MenuDialog({
  open,
  menuValue,
  readonly = false,
  onClose,
}: MenuDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions([
    "DATA_STATUS",
    "MENU_TYPE",
  ]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();
  const { isIconName } = useIcon();

  const { data: actionInfos = [] } = useActionInfos();
  const accessActionInfos = actionInfos.filter(
    (actionInfo) => actionInfo.actionType === ACTION_TYPE.ACCESS,
  );

  const { data: menu, isEnabled: isEditMode } = useMenu({
    menuId: menuValue,
  });

  const isArchived = menu?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_MENU_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_MENU_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_MENU_DELETE]);

  const { mutate: saveMenu } = useMenuSave();
  const { mutate: updateMenu } = useMenuUpdate({
    menuId: menuValue,
  });
  const { mutate: archiveMenu } = useMenuArchive({
    menuId: menuValue,
  });
  const { mutate: restoreMenu } = useMenuRestore({
    menuId: menuValue,
  });
  const { mutate: deleteMenu } = useMenuDelete({
    menuId: menuValue,
  });

  const handleSubmit = (data: Menu, options: { onSuccess: () => void }) => {
    if (isEditMode) {
      updateMenu(
        {
          menuId: data.menuId,
          menuName: data.menuName,
          iconName: data.iconName,
          actionCode: data.actionCode,
        },
        options,
      );
      return;
    }

    saveMenu(data, options);
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveMenu({ menuId: menuValue as string }, options);
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreMenu({ menuId: menuValue as string }, options);
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteMenu({ menuId: menuValue as string }, options);
  };

  return (
    <DetailFormModal<Menu>
      open={open}
      keyValue={menuValue}
      labelKey={TRANSLATION_KEY.menu.label.MENU}
      formValue={menu ?? ({} as Menu)}
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.menuId}
      onSubmit={handleSubmit}
      archiveWarning={translate(
        TRANSLATION_KEY.menu.message.MENU_ARCHIVE_WARNING,
      )}
      deleteWarning={translate(
        TRANSLATION_KEY.menu.message.MENU_DELETE_WARNING,
      )}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.menu.label.MENU_ID)}
        required
      >
        <TextInputField<Menu, "menuId">
          name="menuId"
          label={translate(TRANSLATION_KEY.menu.label.MENU_ID)}
          readonly={isEditMode || formReadonly}
          required
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.menu.label.MENU_NAME)}
        required
      >
        <TextInputField<Menu, "menuName">
          name="menuName"
          label={translate(TRANSLATION_KEY.menu.label.MENU_NAME)}
          required
          readonly={formReadonly}
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.menu.label.MENU_TYPE)}
        required
      >
        <SelectInputField<Menu, "menuType">
          name="menuType"
          label={translate(TRANSLATION_KEY.menu.label.MENU_TYPE)}
          readonly={isEditMode || formReadonly}
          required
          options={getOptions("MENU_TYPE")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.menu.label.URL)}
        required
      >
        <TextInputField<Menu, "url">
          name="url"
          label={translate(TRANSLATION_KEY.menu.label.URL)}
          readonly={isEditMode || formReadonly}
          required
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.menu.label.PARENT_MENU_ID)}
      >
        <TextInputField<Menu, "parentMenuId">
          name="parentMenuId"
          label={translate(TRANSLATION_KEY.menu.label.PARENT_MENU_ID)}
          readonly={isEditMode || formReadonly}
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
        required
      >
        <NumberInputField<Menu, "sortOrder">
          name="sortOrder"
          label={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
          required
          readonly={formReadonly}
          renderProps={{
            min: 1,
          }}
        />
      </DetailForm.Item>
      <DetailForm.Item title={translate(TRANSLATION_KEY.menu.label.ICON_NAME)}>
        <Flex gap={1} align="center" fullWidth>
          <Flex direction="column" grow>
            <TextInputField<Menu, "iconName">
              name="iconName"
              label={translate(TRANSLATION_KEY.menu.label.ICON_NAME)}
              readonly={formReadonly}
              maxLength={50}
              validation={{
                iconName: (value) => {
                  return value && !isIconName(value)
                    ? TRANSLATION_KEY.menu.message.ICON_NAME_VALIDATION_FAILURE
                    : undefined;
                },
              }}
            />
          </Flex>
          <MenuIconGuideButton />
        </Flex>
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.authority.label.ACTION_CODE)}
      >
        <SelectInputField<Menu, "actionCode">
          name="actionCode"
          label={translate(TRANSLATION_KEY.authority.label.ACTION_CODE)}
          readonly={formReadonly}
          options={accessActionInfos.map((actionInfo) => ({
            value: actionInfo.actionCode,
            label: actionInfo.actionCode,
          }))}
        />
      </DetailForm.Item>
      {isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
        >
          <SelectInputField<Menu, "dataStatus">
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
