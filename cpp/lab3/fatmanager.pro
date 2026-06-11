# Template.
TARGET = fatmanager
TEMPLATE = app

# Configs.
CONFIG += c++latest
CONFIG += strict_c++
CONFIG += qt

# Qt modules.
QT += core widgets gui

INCLUDEPATH += .
INCLUDEPATH += include/

HEADERS += \
    include/mainwindow.h \
    include/rightwindow.h \
    include/leftwindow.h \
    include/fatmodel.h

SOURCES += \
    src/mainwindow.cpp \
    src/main.cpp \
    src/rightwindow.cpp \
    src/leftwindow.cpp \
    src/fatmodel.cpp

# Add resources as needed.
# File 'resources.qrc' is expected in the repo's root.
#RESOURCES += \
#    resources.qrc
