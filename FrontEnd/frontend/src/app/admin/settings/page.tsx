"use client";

import {
    Box,
    Card,
    CardContent,
    Typography,
    Switch,
    TextField,
    Button,
    Stack,
    Divider,
} from "@mui/material";

export default function Page() {
    return (
        <Stack spacing={3}>
            {/* Platform Settings */}
            <Card>
                <CardContent>
                    <Typography variant="h6">Platform Settings</Typography>
                    <Divider sx={{ my: 2 }} />

                    <Stack spacing={2}>
                        <TextField
                            label="Platform Name"
                            defaultValue="SattaPatta"
                            fullWidth
                        />
                        <TextField
                            label="Support Email"
                            defaultValue="support@sattapatta.com"
                            fullWidth
                        />
                        <Stack direction="row" alignItems="center" spacing={2}>
                            <Typography>Maintenance Mode</Typography>
                            <Switch />
                        </Stack>
                    </Stack>
                </CardContent>
            </Card>

            {/* Token Settings */}
            <Card>
                <CardContent>
                    <Typography variant="h6">Token Settings</Typography>
                    <Divider sx={{ my: 2 }} />

                    <Stack spacing={2}>
                        <TextField
                            label="Token Price (Rs.)"
                            type="number"
                            defaultValue={100}
                            fullWidth
                        />
                        <TextField
                            label="Tokens Per Listing"
                            type="number"
                            defaultValue={1}
                            fullWidth
                        />
                        <TextField
                            label="Boost Cost (Tokens)"
                            type="number"
                            defaultValue={2}
                            fullWidth
                        />
                    </Stack>
                </CardContent>
            </Card>

            {/* Payment Settings */}
            <Card>
                <CardContent>
                    <Typography variant="h6">Payment Gateways</Typography>
                    <Divider sx={{ my: 2 }} />

                    <Stack spacing={2}>
                        <Stack direction="row" justifyContent="space-between">
                            <Typography>Enable Esewa</Typography>
                            <Switch defaultChecked />
                        </Stack>
                        <Stack direction="row" justifyContent="space-between">
                            <Typography>Enable Khalti</Typography>
                            <Switch defaultChecked />
                        </Stack>
                    </Stack>
                </CardContent>
            </Card>

            {/* Save Button */}
            <Box textAlign="right">
                <Button variant="contained">Save Settings</Button>
            </Box>
        </Stack>
    );
}
