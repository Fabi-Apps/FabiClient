/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

public final class ExitHooks {
    private static final long WAIT_MILLIS = 1500L;

    private ExitHooks() {
    }

    public static boolean add(final String name, final Runnable work) {
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable(){

                @Override
                public void run() {
                    Thread worker = new Thread(new Runnable(){

                        @Override
                        public void run() {
                            try {
                                work.run();
                            }
                            catch (Throwable throwable) {
                                // empty catch block
                            }
                        }
                    }, name + "-work");
                    worker.setDaemon(true);
                    worker.start();
                    try {
                        worker.join(1500L);
                    }
                    catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, name));
            return true;
        }
        catch (RuntimeException exiting) {
            return false;
        }
    }
}

