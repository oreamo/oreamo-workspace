import { useState } from "react";

import dayjs from "dayjs";

import { Card } from "@/components/common/display/Card";
import {
  DataGrid,
  DataGridSaveCallbacks,
  DataGridSavePayload,
} from "@/components/data-grid/DataGrid";
import { ACTION } from "@/constants/action-constant";
import { DATE_TIME_FORMAT } from "@/constants/date-time-constant";
import { GRID_WIDTH } from "@/constants/foundation-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useActiveOptions } from "@/hooks/useActiveOptions";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useTranslate } from "@/hooks/useTranslate";
import { PageInfo } from "@/models/common-model";
import { User } from "@/models/user-model";
import { UserDialog } from "@/pages/setting/system/user-management/_components/UserDialog";
import { useRoleInfos } from "@/resources/authority/useRoleInfos";
import { useUserOperation } from "@/resources/user/useUserOperation";
import { useUserPasswordReset } from "@/resources/user/useUserPasswordReset";
import { useSystemConfirm } from "@/stores/system-dialog-store";
import { useSystemToast } from "@/stores/system-toast-store";

interface UserGridProps {
  rowData?: User[];
  pageInfo?: PageInfo<User>;
  onPaginationChange?: (page: number) => void;
}

export function UserGrid({
  rowData = [],
  pageInfo,
  onPaginationChange,
}: UserGridProps) {
  const [openUserDialog, setOpenUserDialog] = useState(false);
  const [detailUserTarget, setDetailUserTarget] = useState<string>();

  const confirm = useSystemConfirm();
  const toast = useSystemToast();

  const { activeOptions } = useActiveOptions();
  const { translate } = useTranslate();

  const { hasAction, hasActions } = useAuthorization();
  const hasWriteActions = hasActions([
    ACTION.ACT_USER_CREATE,
    ACTION.ACT_USER_UPDATE,
    ACTION.ACT_USER_DELETE,
  ]);
  const hasPasswordResetAction = hasAction(ACTION.ACT_USER_PASSWORD_RESET);

  const { data: roleInfos = [] } = useRoleInfos();

  const { mutate: operateUsers } = useUserOperation();
  const { mutate: resetUserPassword } = useUserPasswordReset();

  const handleSaveUsers = (
    { newRows, editedRows, deletedRows }: DataGridSavePayload<User>,
    { onSuccess }: DataGridSaveCallbacks,
  ) => {
    operateUsers(
      {
        userSaves: newRows.map((row) => ({
          username: row.username,
          name: row.name,
          email: row.email,
          roleCode: row.roleCode,
          isActive: row.isActive,
        })),
        userUpdates: editedRows.map((row) => ({
          username: row.username,
          name: row.name,
          email: row.email,
          roleCode: row.roleCode,
          isActive: row.isActive,
        })),
        userDeletes: deletedRows.map((row) => ({
          username: row.username,
        })),
      },
      { onSuccess },
    );
  };

  const handleAddUser = () => {
    setOpenUserDialog(true);
  };

  const handleResetUserPassword = (data: User) => {
    const messageVariables = {
      username: data.username,
    };

    confirm({
      content: translate(
        TRANSLATION_KEY.user.message.USER_PASSWORD_RESET_CONFIRM,
        messageVariables,
      ),
      onConfirm: () => {
        resetUserPassword(
          { username: data.username },
          {
            onSuccess: () => {
              toast({
                type: "success",
                message: translate(
                  TRANSLATION_KEY.user.message.USER_PASSWORD_RESET_SUCCESS,
                  messageVariables,
                ),
              });
            },
          },
        );
      },
    });
  };

  const handleDetailUser = (data: User) => {
    setOpenUserDialog(true);
    setDetailUserTarget(data.username);
  };

  const handleCloseUserDialog = () => {
    setOpenUserDialog(false);
    setDetailUserTarget(undefined);
  };

  return (
    <Card>
      <DataGrid<User>
        title={translate(TRANSLATION_KEY.user.label.USER)}
        visibleRowCount={10}
        readonly={!hasWriteActions && !hasPasswordResetAction}
        rowData={rowData}
        columnDefs={[
          {
            field: "username",
            headerName: translate(TRANSLATION_KEY.user.label.USERNAME),
            minWidth: GRID_WIDTH.lg,
            flex: 1,
            editable: true,
            context: {
              required: true,
              cell: {
                type: "text",
                addable: true,
              },
            },
          },
          {
            field: "name",
            headerName: translate(TRANSLATION_KEY.user.label.NAME),
            minWidth: GRID_WIDTH.lg,
            flex: 1,
            editable: true,
            context: {
              required: true,
              cell: {
                type: "text",
              },
            },
          },
          {
            field: "email",
            headerName: translate(TRANSLATION_KEY.user.label.EMAIL),
            minWidth: GRID_WIDTH.lg,
            flex: 1,
            editable: true,
            context: {
              required: true,
              cell: {
                type: "text",
              },
            },
          },
          {
            colId: "passwordReset",
            headerName: translate(TRANSLATION_KEY.user.label.PASSWORD),
            width: GRID_WIDTH.lg,
            context: {
              align: "center",
              visible: ({ gridMode }) => {
                return gridMode === "edit" && hasPasswordResetAction;
              },
              cell: {
                type: "button",
                label: translate(TRANSLATION_KEY.common.label.RESET),
                onClick: handleResetUserPassword,
                visible: ({ rowState }) => rowState !== "new",
              },
            },
          },
          {
            field: "roleCode",
            headerName: translate(TRANSLATION_KEY.authority.label.ROLE),
            minWidth: GRID_WIDTH.lg,
            flex: 1,
            editable: true,
            context: {
              required: true,
              cell: {
                type: "select",
                options: roleInfos.map((roleInfo) => ({
                  value: roleInfo.roleCode,
                  label: roleInfo.roleName,
                })),
              },
            },
          },
          {
            field: "isActive",
            headerName: translate(TRANSLATION_KEY.common.label.IS_ACTIVE),
            width: GRID_WIDTH.md,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "select",
                options: activeOptions,
              },
            },
          },
          {
            field: "createdBy",
            headerName: translate(TRANSLATION_KEY.common.label.CREATED_BY),
            width: GRID_WIDTH.md,
          },
          {
            field: "createdAt",
            headerName: translate(TRANSLATION_KEY.common.label.CREATED_AT),
            context: {
              align: "center",
            },
            valueFormatter: (params) => {
              return params.value
                ? dayjs(params.value).format(DATE_TIME_FORMAT)
                : "";
            },
          },
          {
            field: "updatedBy",
            headerName: translate(TRANSLATION_KEY.common.label.UPDATED_BY),
            width: GRID_WIDTH.md,
          },
          {
            field: "updatedAt",
            headerName: translate(TRANSLATION_KEY.common.label.UPDATED_AT),
            context: {
              align: "center",
            },
            valueFormatter: (params) => {
              return params.value
                ? dayjs(params.value).format(DATE_TIME_FORMAT)
                : "";
            },
          },
        ]}
        onAdd={handleAddUser}
        onDetail={handleDetailUser}
        onSave={handleSaveUsers}
        pageInfo={pageInfo}
        onPaginationChange={onPaginationChange}
      />
      {openUserDialog && (
        <UserDialog
          open={openUserDialog}
          userValue={detailUserTarget}
          readonly={!hasWriteActions}
          onClose={handleCloseUserDialog}
        />
      )}
    </Card>
  );
}
