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
import { PageInfo } from "@/models/common-model";
import { Translation } from "@/models/translation-model";
import { TranslationDialog } from "@/pages/setting/system/translation-management/_components/TranslationDialog";
import { useTranslationOperation } from "@/resources/translation/useTranslationOperation";

interface TranslationGridProps {
  rowData?: Translation[];
  pageInfo?: PageInfo<Translation>;
  onPaginationChange?: (page: number) => void;
}

export function TranslationGrid({
  rowData = [],
  pageInfo,
  onPaginationChange,
}: TranslationGridProps) {
  const [openTranslationDialog, setOpenTranslationDialog] = useState(false);
  const [editTranslationTarget, setEditTranslationTarget] =
    useState<Translation>();

  const { getCodeOptions: getOptions } = useCodeOptions([
    "TRANSLATION_GROUP",
    "TRANSLATION_TYPE",
    "TRANSLATION_LOCALE",
  ]);
  const { activeOptions, getActiveName } = useActiveOptions();
  const { translate } = useTranslate();

  const { hasActions } = useAuthorization();
  const hasWriteActions = hasActions([
    ACTION.ACT_TRANSLATION_CREATE,
    ACTION.ACT_TRANSLATION_UPDATE,
    ACTION.ACT_TRANSLATION_DELETE,
  ]);

  const { mutate: operateTranslations } = useTranslationOperation();

  const handleAddTranslation = () => {
    setOpenTranslationDialog(true);
  };

  const handleSaveTranslations = (
    { newRows, editedRows, deletedRows }: DataGridSavePayload<Translation>,
    { onSuccess }: DataGridSaveCallbacks,
  ) => {
    operateTranslations(
      {
        translationSaves: newRows.map((row) => ({
          translationGroup: row.translationGroup,
          translationType: row.translationType,
          translationCode: row.translationCode,
          translationLocale: row.translationLocale,
          translationContent: row.translationContent,
          isActive: row.isActive,
        })),
        translationUpdates: editedRows.map((row) => ({
          translationGroup: row.translationGroup,
          translationType: row.translationType,
          translationCode: row.translationCode,
          translationLocale: row.translationLocale,
          translationContent: row.translationContent,
          isActive: row.isActive,
        })),
        translationDeletes: deletedRows.map((row) => ({
          translationGroup: row.translationGroup,
          translationType: row.translationType,
          translationCode: row.translationCode,
          translationLocale: row.translationLocale,
        })),
      },
      { onSuccess },
    );
  };

  const handleDetailTranslation = (data: Translation) => {
    setOpenTranslationDialog(true);
    setEditTranslationTarget(data);
  };

  const handleCloseTranslationDialog = () => {
    setOpenTranslationDialog(false);
    setEditTranslationTarget(undefined);
  };

  return (
    <Card>
      <DataGrid<Translation>
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION)}
        readonly={!hasWriteActions}
        rowData={rowData}
        columnDefs={[
          {
            field: "translationGroup",
            headerName: translate(
              TRANSLATION_KEY.translation.label.TRANSLATION_GROUP,
            ),
            width: GRID_WIDTH.lg,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "select",
                options: getOptions("TRANSLATION_GROUP"),
                addable: true,
              },
            },
          },
          {
            field: "translationType",
            headerName: translate(
              TRANSLATION_KEY.translation.label.TRANSLATION_TYPE,
            ),
            width: GRID_WIDTH.lg,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "select",
                options: getOptions("TRANSLATION_TYPE"),
                addable: true,
              },
            },
          },
          {
            field: "translationCode",
            headerName: translate(
              TRANSLATION_KEY.translation.label.TRANSLATION_CODE,
            ),
            width: GRID_WIDTH.xl,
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
            field: "translationLocale",
            headerName: translate(
              TRANSLATION_KEY.translation.label.TRANSLATION_LOCALE,
            ),
            width: GRID_WIDTH.lg,
            editable: true,
            context: {
              align: "center",
              required: true,
              cell: {
                type: "select",
                options: getOptions("TRANSLATION_LOCALE"),
                addable: true,
              },
            },
          },
          {
            field: "translationContent",
            headerName: translate(
              TRANSLATION_KEY.translation.label.TRANSLATION_CONTENT,
            ),
            flex: 1,
            minWidth: GRID_WIDTH.xl,
            editable: true,
            context: {
              required: true,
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
        onAdd={handleAddTranslation}
        onDetail={handleDetailTranslation}
        onSave={handleSaveTranslations}
        pageInfo={pageInfo}
        onPaginationChange={onPaginationChange}
      />
      {openTranslationDialog && (
        <TranslationDialog
          open={openTranslationDialog}
          translationGroup={editTranslationTarget?.translationGroup}
          translationType={editTranslationTarget?.translationType}
          translationCode={editTranslationTarget?.translationCode}
          translationLocale={editTranslationTarget?.translationLocale}
          readonly={!hasWriteActions}
          onClose={handleCloseTranslationDialog}
        />
      )}
    </Card>
  );
}
