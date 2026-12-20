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
import { CommonCode } from "@/models/code-model";
import { PageInfo } from "@/models/common-model";
import { CommonCodeDialog } from "@/pages/setting/system/code-management/_components/CommonCodeDialog";
import { useCommonCodeOperation } from "@/resources/code/useCommonCodeOperation";

interface CommonCodeGridProps {
  groupCode: string;
  rowData?: CommonCode[];
  pageInfo?: PageInfo<CommonCode>;
  onPaginationChange?: (page: number) => void;
}

export function CommonCodeGrid({
  groupCode,
  rowData = [],
  pageInfo,
  onPaginationChange,
}: CommonCodeGridProps) {
  const [openCommonCodeDialog, setOpenCommonCodeDialog] = useState(false);
  const [editCommonCodeTarget, setEditCommonCodeTarget] = useState<string>();

  const { activeOptions, getActiveName } = useActiveOptions();
  const { translate } = useTranslate();

  const { hasActions } = useAuthorization();
  const hasWriteActions = hasActions([
    ACTION.ACT_COMMON_CODE_CREATE,
    ACTION.ACT_COMMON_CODE_UPDATE,
    ACTION.ACT_COMMON_CODE_DELETE,
  ]);

  const { mutate: operateCommonCodes } = useCommonCodeOperation();

  const handleAddCommonCode = () => {
    setOpenCommonCodeDialog(true);
  };

  const handleSaveCommonCodes = (
    { newRows, editedRows, deletedRows }: DataGridSavePayload<CommonCode>,
    { onSuccess }: DataGridSaveCallbacks,
  ) => {
    operateCommonCodes(
      {
        commonCodeSaves: newRows.map((row) => ({
          groupCode: row.groupCode,
          commonCode: row.commonCode,
          commonCodeName: row.commonCodeName,
          commonCodeDescription: row.commonCodeDescription,
          isActive: row.isActive,
          sortOrder: row.sortOrder,
        })),
        commonCodeUpdates: editedRows.map((row) => ({
          groupCode: row.groupCode,
          commonCode: row.commonCode,
          commonCodeName: row.commonCodeName,
          commonCodeDescription: row.commonCodeDescription,
          isActive: row.isActive,
        })),
        commonCodeDeletes: deletedRows.map((row) => ({
          groupCode: row.groupCode,
          commonCode: row.commonCode,
        })),
      },
      { onSuccess },
    );
  };

  const handleDetailCommonCode = (data: CommonCode) => {
    setOpenCommonCodeDialog(true);
    setEditCommonCodeTarget(data.commonCode);
  };

  const handleCloseCommonCodeDialog = () => {
    setOpenCommonCodeDialog(false);
    setEditCommonCodeTarget(undefined);
  };

  return (
    <Card>
      <DataGrid<CommonCode>
        gridId="common-code-grid"
        title={translate(TRANSLATION_KEY.code.label.COMMON_CODE)}
        visibleRowCount={5}
        readonly={!hasWriteActions}
        rowData={rowData}
        columnDefs={[
          {
            field: "groupCode",
            headerName: translate(TRANSLATION_KEY.code.label.GROUP_CODE),
            width: GRID_WIDTH.lg,
            context: {
              required: true,
            },
          },
          {
            field: "commonCode",
            headerName: translate(TRANSLATION_KEY.code.label.COMMON_CODE),
            width: GRID_WIDTH.lg,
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
            field: "commonCodeName",
            headerName: translate(TRANSLATION_KEY.code.label.COMMON_CODE_NAME),
            width: GRID_WIDTH.xl,
            editable: true,
            context: {
              required: true,
            },
          },
          {
            field: "commonCodeDescription",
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
                addable: true,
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
        rowDefaultValue={{ groupCode }}
        onAdd={handleAddCommonCode}
        onDetail={handleDetailCommonCode}
        onSave={handleSaveCommonCodes}
        pageInfo={pageInfo}
        onPaginationChange={onPaginationChange}
      />
      {openCommonCodeDialog && (
        <CommonCodeDialog
          open={openCommonCodeDialog}
          groupCode={groupCode}
          commonCodeValue={editCommonCodeTarget}
          readonly={!hasWriteActions}
          onClose={handleCloseCommonCodeDialog}
        />
      )}
    </Card>
  );
}
