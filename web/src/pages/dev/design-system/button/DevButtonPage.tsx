import { useState } from "react";

import { styled } from "@mui/material";

import { Button, ButtonProps } from "@/components/common/button/Button";
import { IconButton } from "@/components/common/button/IconButton";
import { Switch } from "@/components/common/button/Switch";
import { Toggle, ToggleOptions } from "@/components/common/button/Toggle";
import { Icon } from "@/components/common/display/Icon";
import { Text } from "@/components/common/display/Text";
import { Flex } from "@/components/common/layout/Flex";
import { Grid } from "@/components/common/layout/Grid";
import { PageLayout } from "@/pages/_components/PageLayout";
import { DevCardGrid } from "@/pages/dev/_components/DevCardGrid";
import { DevComponentCard } from "@/pages/dev/_components/DevComponentCard";

type ButtonStatus = NonNullable<ButtonProps["status"]>;
type ButtonSize = NonNullable<ButtonProps["size"]>;

const STATUSES = [
  "submit",
  "default",
  "navigate",
  "caution",
] as const satisfies ButtonStatus[];

const SIZE_OPTIONS: ToggleOptions[] = [
  { value: "small", label: "small" },
  { value: "medium", label: "medium" },
  { value: "large", label: "large" },
];

const SIZES = ["small", "medium", "large"] as const;

const TOGGLE_OPTIONS: ToggleOptions[] = [
  { value: "apple", label: "Apple" },
  { value: "banana", label: "Banana" },
  { value: "cherry", label: "Cherry" },
];

const TOGGLE_ICON_OPTIONS: ToggleOptions[] = [
  { value: "left", label: <Icon iconName="FormatAlignLeft" size="sm" /> },
  {
    value: "center",
    label: <Icon iconName="FormatAlignCenter" size="sm" />,
  },
  { value: "right", label: <Icon iconName="FormatAlignRight" size="sm" /> },
];

export function DevButtonPage() {
  const [toggleValue, setToggleValue] = useState<string | undefined>("apple");
  const [toggleIconValue, setToggleIconValue] = useState<string | undefined>(
    "left",
  );
  const [switchChecked, setSwitchChecked] = useState(true);
  const [buttonSize, setButtonSize] = useState<ButtonSize>("medium");
  const [buttonDisabled, setButtonDisabled] = useState(false);
  const [buttonLoading, setButtonLoading] = useState(false);
  const [buttonTooltip, setButtonTooltip] = useState(false);

  const handleToggleChange = (value?: string) => {
    setToggleValue(value);
  };

  const handleToggleIconChange = (value?: string) => {
    setToggleIconValue(value);
  };

  const handleSwitchChange = (checked: boolean) => {
    setSwitchChecked(checked);
  };

  const handleButtonSizeChange = (value?: string) => {
    if (!value) return;

    setButtonSize(value as ButtonSize);
  };

  const handleButtonDisabledChange = (checked: boolean) => {
    setButtonDisabled(checked);
  };

  const handleButtonLoadingChange = (checked: boolean) => {
    setButtonLoading(checked);
  };

  const handleButtonTooltipChange = (checked: boolean) => {
    setButtonTooltip(checked);
  };

  const buttonCode = `<Button ${[
    `status="..."`,
    `size="${buttonSize}"`,
    buttonDisabled && "disabled",
    buttonLoading && "loading",
    buttonTooltip && "tooltip={{ message: ... }}",
  ]
    .filter(Boolean)
    .join(" ")}>`;

  return (
    <PageLayout>
      <Flex direction="column" gap={4}>
        <DevComponentCard title="Button">
          <Grid columns={{ desktop: 2, phone: 1 }} gap={4}>
            <Flex direction="column" gap={3}>
              <Flex direction="column" gap={1}>
                <Text size="xs" color="secondary">
                  size
                </Text>
                <Toggle
                  size="small"
                  options={SIZE_OPTIONS}
                  value={buttonSize}
                  onChange={handleButtonSizeChange}
                />
              </Flex>
              <Flex gap={3} wrap>
                <Switch
                  label="disabled"
                  checked={buttonDisabled}
                  onChange={handleButtonDisabledChange}
                />
                <Switch
                  label="loading"
                  checked={buttonLoading}
                  onChange={handleButtonLoadingChange}
                />
                <Switch
                  label="tooltip"
                  checked={buttonTooltip}
                  onChange={handleButtonTooltipChange}
                />
              </Flex>
            </Flex>
            <Flex direction="column" gap={2}>
              <StyledButtonPreview align="center" justify="center" gap={3} wrap>
                {STATUSES.map((status) => (
                  <Button
                    key={status}
                    status={status}
                    size={buttonSize}
                    disabled={buttonDisabled}
                    loading={buttonLoading}
                    tooltip={
                      buttonTooltip
                        ? { message: "This is a tooltip" }
                        : undefined
                    }
                  >
                    {status}
                  </Button>
                ))}
              </StyledButtonPreview>
              <StyledButtonCode>
                <Text size="sm" color="inherit">
                  {buttonCode}
                </Text>
              </StyledButtonCode>
            </Flex>
          </Grid>
        </DevComponentCard>

        <DevCardGrid>
          <DevComponentCard title="Icon Button">
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  size
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                {SIZES.map((size) => (
                  <IconButton key={size} iconName="Edit" size={size} />
                ))}
              </Flex>
            </StyledVariantContainer>
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  outlined
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                {SIZES.map((size) => (
                  <IconButton
                    key={size}
                    iconName="Edit"
                    size={size}
                    variant="outlined"
                  />
                ))}
              </Flex>
            </StyledVariantContainer>
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  state
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                <IconButton iconName="Search" />
                <IconButton iconName="Search" disabled />
                <IconButton iconName="Add" variant="outlined" />
                <IconButton iconName="Delete" variant="outlined" disabled />
              </Flex>
            </StyledVariantContainer>
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  tooltip
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                <IconButton
                  iconName="Info"
                  tooltip={{ message: "This is a tooltip" }}
                />
              </Flex>
            </StyledVariantContainer>
          </DevComponentCard>

          <DevComponentCard title="Toggle">
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  label
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                <Toggle
                  options={TOGGLE_OPTIONS}
                  value={toggleValue}
                  onChange={handleToggleChange}
                />
              </Flex>
            </StyledVariantContainer>
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  icon
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                <Toggle
                  options={TOGGLE_ICON_OPTIONS}
                  value={toggleIconValue}
                  onChange={handleToggleIconChange}
                />
              </Flex>
            </StyledVariantContainer>
          </DevComponentCard>

          <DevComponentCard title="Switch">
            <StyledVariantContainer gap={6} align="center" wrap>
              <StyledLabelContainer direction="column">
                <Text size="xs" color="secondary">
                  state
                </Text>
              </StyledLabelContainer>
              <Flex gap={3} align="center" wrap>
                <Switch
                  checked={switchChecked}
                  label="Switch"
                  onChange={handleSwitchChange}
                />
              </Flex>
            </StyledVariantContainer>
          </DevComponentCard>
        </DevCardGrid>
      </Flex>
    </PageLayout>
  );
}

const StyledVariantContainer = styled(Flex)(({ theme }) => ({
  padding: theme.spacing(3, 4),

  borderRadius: theme.shape.borderRadiusScale.md,

  "&:hover": {
    backgroundColor: theme.palette.scale[50],
  },
}));

const StyledLabelContainer = styled(Flex)(() => ({
  width: 80,
  minWidth: 80,
}));

const StyledButtonPreview = styled(Flex)(({ theme }) => ({
  minHeight: 160,

  padding: theme.spacing(3),

  border: `1px dashed ${theme.palette.scale[300]}`,
  borderRadius: theme.shape.borderRadiusScale.md,

  backgroundColor: theme.palette.scale[50],
}));

const StyledButtonCode = styled(Flex)(({ theme }) => ({
  padding: theme.spacing(2, 3),

  overflowX: "auto",

  borderRadius: theme.shape.borderRadiusScale.md,

  backgroundColor: theme.palette.scale[900],
  color: theme.palette.scale[0],
}));
