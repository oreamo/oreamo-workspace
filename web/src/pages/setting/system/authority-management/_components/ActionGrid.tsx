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
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Action } from "@/models/authority-model";
import { PageInfo } from "@/models/common-model";
import { ActionDialog } from "@/pages/setting/system/authority-management/_components/ActionDialog";
import { useActionOperation } from "@/resources/authority/useActionOperation";

interface ActionGridProps {
  rowData?: Action[];
  pageInfo?: PageInfo<Action>;
  onPaginationChange?: (page: number) => void;
}

export function ActionGrid({
  rowData = [],
  pageInfo,
  onPaginationChange,
}: ActionGridProps) {
  const [openActionDialog, setOpenActionDialog] = useState(false);
  const [editActionTarget, setEditActionTarget] = useState<string>();

  const { getCodeOptions: getOptions, getCodeName: getOptionName } =
    useCodeOptions(["ACTION_TYPE"]);
  const { activeOptions, getActiveName } = useActiveOptions();
  const { translate } = useTranslate();

  const { hasActions } = useAuthorization();
  const hasWriteActions = hasActions([
    ACTION.ACT_ACTION_CREATE,
    ACTION.ACT_ACTION_UPDATE,
    ACTION.ACT_ACTION_DELETE,
  ]);

  const { mutate: operateActions } = useActionOperation();

  const handleAddAction = () => {
    setOpenActionDialog(true);
  };

  const handleSaveActions = (
    { newRows, editedRows, deletedRows }: DataGridSavePayload<Action>,
    { onSuccess }: DataGridSaveCallbacks,
  ) => {
    operateActions(
      {
        actionSaves: newRows.map((row) => ({
          actionCode: row.actionCode,
          actionName: row.actionName,
          actionType: row.actionType,
          actionDescription: row.actionDescription,
          sortOrder: row.sortOrder,
          isActive: row.isActive,
        })),
        actionUpdates: editedRows.map((row) => ({
          actionCode: row.actionCode,
          actionName: row.actionName,
          actionDescription: row.actionDescription,
          sortOrder: row.sortOrder,
          isActive: row.isActive,
        })),
        actionDeletes: deletedRows.map((row) => ({
          actionCode: row.actionCode,
        })),
      },
      { onSuccess },
    );
  };

  const handleDetailAction = (data: Action) => {
    setOpenActionDialog(true);
    setEditActionTarget(data.actionCode);
  };

  const handleCloseActionDialog = () => {
    setOpenActionDialog(false);
    setEditActionTarget(undefined);
  };

  return (
    <Card grow>
      <DataGrid<Action>
        gridId="action-grid"
        title={translate(TRANSLATION_KEY.authority.label.ACTION)}
        grow
        readonly={!hasWriteActions}
        rowData={rowData}
        columnDefs={[
          {
            field: "actionCode",
            headerName: translate(TRANSLATION_KEY.authority.label.ACTION_CODE),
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
            field: "actionName",
            headerName: translate(TRANSLATION_KEY.authority.label.ACTION_NAME),
            minWidth: GRID_WIDTH.lg,
            flex: 1,
            editable: true,
            context: {
              required: true,
            },
          },
          {
            field: "actionType",
            headerName: translate(TRANSLATION_KEY.authority.label.ACTION_TYPE),
            width: GRID_WIDTH.md,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "select",
                options: getOptions("ACTION_TYPE"),
                addable: true,
              },
            },
            valueFormatter: (params) => {
              return getOptionName("ACTION_TYPE", params.value) ?? "";
            },
          },
          {
            field: "actionDescription",
            headerName: translate(TRANSLATION_KEY.common.label.DESCRIPTION),
            flex: 1,
            minWidth: GRID_WIDTH.xl,
            editable: true,
          },
          {
            field: "sortOrder",
            headerName: translate(TRANSLATION_KEY.common.label.SORT_ORDER),
            width: GRID_WIDTH.md,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "number",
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
            valueFormatter: (params) => {
              return getActiveName(params.value);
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
        pageInfo={pageInfo}
        onPaginationChange={onPaginationChange}
        onAdd={handleAddAction}
        onDetail={handleDetailAction}
        onSave={handleSaveActions}
      />
      {openActionDialog && (
        <ActionDialog
          open={openActionDialog}
          actionValue={editActionTarget}
          readonly={!hasWriteActions}
          onClose={handleCloseActionDialog}
        />
      )}
    </Card>
  );
}
