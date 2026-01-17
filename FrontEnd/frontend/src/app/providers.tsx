"use client";

import { Provider as ReduxProvider } from "react-redux";
import { store } from "@/src/store/store";

import { ThemeProvider, CssBaseline, createTheme } from "@mui/material";

const theme = createTheme({
    palette: {
        mode: "light", // change to "dark" later if needed
    },
});

export default function Providers({
                                      children,
                                  }: {
    children: React.ReactNode;
}) {
    return (
        <ReduxProvider store={store}>
            <ThemeProvider theme={theme}>
                <CssBaseline />
                {children}
            </ThemeProvider>
        </ReduxProvider>
    );
}
