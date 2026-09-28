// grabkey: takes exclusive control (EVIOCGRAB) of the TCL NXTPAPER slider
// input device ("tswt") so Android never receives its key events.
// Runs until killed or reboot. Usage: grabkey [device-name]
#include <dirent.h>
#include <fcntl.h>
#include <linux/input.h>
#include <signal.h>
#include <stdio.h>
#include <string.h>
#include <sys/ioctl.h>
#include <time.h>
#include <unistd.h>

static int open_by_name(const char *want) {
    DIR *d = opendir("/dev/input");
    if (!d) return -1;
    struct dirent *e;
    while ((e = readdir(d))) {
        if (strncmp(e->d_name, "event", 5)) continue;
        char path[64], name[80] = {0};
        snprintf(path, sizeof path, "/dev/input/%s", e->d_name);
        int fd = open(path, O_RDONLY | O_CLOEXEC);
        if (fd < 0) continue;
        if (ioctl(fd, EVIOCGNAME(sizeof name - 1), name) >= 0 && !strcmp(name, want)) {
            fprintf(stderr, "found %s at %s\n", want, path);
            closedir(d);
            return fd;
        }
        close(fd);
    }
    closedir(d);
    return -1;
}

int main(int argc, char **argv) {
    const char *want = argc > 1 ? argv[1] : "tswt";
    signal(SIGHUP, SIG_IGN);
    for (;;) {
        int fd = open_by_name(want);
        if (fd < 0) { fprintf(stderr, "device %s not found, retry in 5s\n", want); sleep(5); continue; }
        if (ioctl(fd, EVIOCGRAB, 1) < 0) { perror("EVIOCGRAB"); close(fd); sleep(5); continue; }
        fprintf(stderr, "grabbed; key events are now swallowed\n");
        struct input_event ev;
        for (;;) {
            ssize_t n = read(fd, &ev, sizeof ev);
            if (n != (ssize_t)sizeof ev) { perror("read"); break; }
            if (ev.type == EV_KEY) {
                time_t t = time(NULL); char ts[32];
                strftime(ts, sizeof ts, "%F %T", localtime(&t));
                fprintf(stderr, "%s swallowed key code=%u value=%d\n", ts, ev.code, ev.value);
            }
        }
        close(fd);
        sleep(2);
    }
}
